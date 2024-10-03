package com.fertail.istock.activity

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fertail.istock.BuildConfig
import com.fertail.istock.commonApplication.CommonInterface
import com.fertail.istock.R
import com.fertail.istock.databinding.ActivityVerificationDetailsNewBinding
import com.fertail.istock.databinding.ItemPhysicslObsBinding
import com.fertail.istock.commonApplication.iStockApplication
import com.fertail.istock.databinding.BinLocationLayoutBinding
import com.fertail.istock.databinding.VendorLayoutBinding
import com.fertail.istock.model.*
import com.fertail.istock.ui.ScannerActivity
import com.fertail.istock.ui.bottomsheet.ChooseModifierBottomsheet
import com.fertail.istock.ui.bottomsheet.ChooseNounBottomsheet
import com.fertail.istock.ui.bottomsheet.ChooseSiteBottomSheetNew
import com.fertail.istock.ui.bottomsheet.FunctionalLocationChooseBottomsheet
import com.fertail.istock.ui.dataclass.CustomAdapter
import com.fertail.istock.ui.dataclass.CustomBottomSheetDialogFragment
import com.fertail.istock.ui.dataclass.ImageClass
import com.fertail.istock.ui.dataclass.actionSelected
import com.fertail.istock.ui.verification.adapter.AttributesAdapter
import com.fertail.istock.util.CommonUtils
import com.fertail.istock.util.GenericRecyclerAdapter
import com.fertail.istock.util.NetworkUtils
import com.fertail.istock.util.SessionManager
import com.fertail.istock.util.UriWithDate
import com.fertail.istock.view_model.FileUploadViewModel
import com.fertail.istock.view_model.GetAllMasterViewModel
import com.fertail.istock.view_model.GetNounViewModel
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.normal.TedPermission
import dagger.hilt.android.AndroidEntryPoint
import id.zelory.compressor.Compressor
import jxl.Workbook
import jxl.format.Colour
import jxl.write.Label
import jxl.write.WritableCell
import jxl.write.WritableCellFormat
import jxl.write.WritableFont
import jxl.write.WritableSheet
import jxl.write.WritableWorkbook
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*


@AndroidEntryPoint
class VerificationDetailsNewActivity : BaseActivity(), actionSelected {
    lateinit var binding: ActivityVerificationDetailsNewBinding
    var isneedtoSave = true
    var cal = Calendar.getInstance()
    var mAction: String = ""
    private var uri: Uri? = null
    var cameraorgallery: String = ""
    lateinit var fileUploadViewModel: FileUploadViewModel
    private lateinit var session: SessionManager
    var masterData: GetAllMasterDataResponse? = null
    lateinit var viewModel: GetAllMasterViewModel
    private val getNounViewModel: GetNounViewModel by viewModels()
    private val nounList: ArrayList<NounTable> = ArrayList()
    private val uriArrayList = ArrayList<Uri>()
    private lateinit var speechRecognizer: SpeechRecognizer
    private val REQUEST_RECORD_AUDIO_PERMISSION = 200
    private lateinit var speechResultLauncher: ActivityResultLauncher<Intent>
    private var targetTextView: EditText? = null
    var lastSelectedItem: String=""


    private val activityLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()) {
            if (it.resultCode == Activity.RESULT_OK) {
                val data = ImageClass()
                if (cameraorgallery == GALLERYTEXT) {
                    data.uri = it.data!!.data
                } else {
                    data.uri = uri
                }

                getContactBitmapFromURI(iStockApplication.appController!!, data.uri)?.let { it1 ->
                    val companyName = "CODASOL"
                    val modifiedBitmap = addTextToImage(iStockApplication.appController!!, it1, companyName)
                    saveBitmapIntoSDCardImage(iStockApplication.appController!!, modifiedBitmap).let {
                        if (it != null) {
                            lifecycleScope.launch {
                                Compressor.compress(this@VerificationDetailsNewActivity, it).let {
                                    if (NetworkUtils.isConnected(this@VerificationDetailsNewActivity)) {
                                        fileUploadViewModel.uploadFile(it.name, it)
                                        if (mAction.equals(idAddNamePlate)) {
                                            recognizeText(
                                                InputImage.fromFilePath(
                                                    this@VerificationDetailsNewActivity, data.uri!!))
                                        }
                                    } else {
                                        when (mAction) {
                                            addMaterialImage -> {
                                                //todo change new
//                                                mPVData.assetImages.matImgs.add(it.absolutePath)
                                                mPVData.assetImages.assetImage.add(it.absolutePath)
                                                loadMaterialImage()
                                            }

                                            cameraIvVendor ->{
                                                mPVData.assetImages.matImgs.add(it.absolutePath)
                                                loadPhysicalImage()
                                            }

                                            cameraIvBinLocation->{
                                                mPVData.assetImages.newTagImage.add(it.absolutePath)
                                                loadBinImage()
                                            }

                                            tagImage->{
                                                mPVData.assetImages.oldTagImage!!.add(it.absolutePath)
                                                loadTagImage()
                                            }

                                            idAddNamePlate -> {
                                                mPVData.assetImages.nameplateImgs.add(it.absolutePath)
                                                loadNamePlateImage()
                                                recognizeText(
                                                    InputImage.fromFilePath(
                                                        this@VerificationDetailsNewActivity,
                                                        data.uri!!
                                                    )
                                                )
                                            }
                                        }
                                    }

                                }
                            }
                        }
                    }
                }

            }

        }

    companion object {
        var mPVData = PVData()
        fun start(caller: Context, data: PVData) {
            val intent = Intent(caller, VerificationDetailsNewActivity::class.java)
            mPVData = data
            caller.startActivity(intent)
        }

    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVerificationDetailsNewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        fileUploadViewModel = ViewModelProvider(this)[FileUploadViewModel::class.java]
        viewModel = ViewModelProvider(this)[GetAllMasterViewModel::class.java]

        EventBus.getDefault().register(this)
        session = SessionManager(this)
        observeViewModel()
        initViewClicks()
        observeDatabase()


        speechResultLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                val matches = result.data!!.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                if (!matches.isNullOrEmpty()) {
                    val recognizedText = matches[0].uppercase(Locale.getDefault())
                    targetTextView?.append(" $recognizedText") // Append the new recognized text to the TextView
                }
            }
        }

        if (iStockApplication.appPreference.KEY_All_Master.equals("")) {
//            viewModel.getAllMaster()
        } else {
            val gson = Gson()
            val jsonString =
                iStockApplication.appPreference.KEY_All_Master // Assuming this is your JSON string
            val myType = object : TypeToken<GetAllMasterDataResponse>() {}.type

            try {
                masterData = gson.fromJson<GetAllMasterDataResponse>(jsonString, myType)
            } catch (e: JsonSyntaxException) {
                e.printStackTrace()
            }
            updateData()
        }
        updateData()
    }



    private fun observeDatabase() {
        lifecycleScope.launch {
            getNounViewModel.getAllDictionary().collectLatest {
                nounList.clear()
                nounList.addAll(it)
                if (it.isEmpty()) {
                    getNounViewModel.getDictionary()
                }
            }
        }
    }



    private fun initViewClicks() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions()
        }


        if(mPVData.lanId=="1"){
            binding.sysTitleTxt.text="Material Code"
            binding.sysValue.isFocusable=true
        }else{
            binding.sysTitleTxt.text="System Balance"
            binding.sysValue.isFocusable=false
        }

        binding.imageViewAudio.setOnClickListener {startSpeechRecognition(binding.idRemark) }


        binding.scanImage.setOnClickListener {
            TedPermission.create()
                .setPermissionListener(object : PermissionListener {
                    override fun onPermissionGranted() {
                        ScannerActivity.start(this@VerificationDetailsNewActivity, object : actionSelected {
                            override fun optionChosen(action: String, from: String) {
                                binding.oldTagId.text = action
                                mPVData.oldTagNo = action
                            }
                        })
                    }

                    override fun onPermissionDenied(deniedPermissions: List<String>) {}
                })
                .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                .setPermissions(
                    Manifest.permission.CAMERA)
                .check()

        }


        binding.idClear.setOnClickListener {
            binding.oldTagId.text = ""
            mPVData.oldTagNo = ""
        }


        binding.btnSave.setOnClickListener {
            saveDataToLocal()
        }

        binding.imgBack.setOnClickListener {
            onBackPressed()
        }



        binding.remarkTxt.setOnClickListener {
            val conditions = arrayListOf(
                "MATCH",
                "ZERO",
                "LESS",
                "MORE",
                "MIXED")

            var modalBottomSheet: ChooseSiteBottomSheetNew? = null
            modalBottomSheet = ChooseSiteBottomSheetNew(conditions,"remark",object : ItemSelectedForNoune {
                override fun selectedItem(name: String) {
                    if (name.isNotEmpty()){
                        binding.remarkTxt.text=name
                    }
                    modalBottomSheet?.dismiss()

                }
            })

            modalBottomSheet.show(
                supportFragmentManager,
                FunctionalLocationChooseBottomsheet.TAG)
        }

        binding.tagIv.setOnClickListener {
            val bottomSheetFilterDialogFragment = CustomBottomSheetDialogFragment(tagImage, this)
            bottomSheetFilterDialogFragment.show(supportFragmentManager, "bottomSheetFrag")
        }


        binding.addMaterialImage.setOnClickListener {
            val bottomSheetFilterDialogFragment = CustomBottomSheetDialogFragment(addMaterialImage, this)
            bottomSheetFilterDialogFragment.show(supportFragmentManager, "bottomSheetFrag")
        }

        binding.idAddNamePlate.setOnClickListener {
            val bottomSheetFilterDialogFragment = CustomBottomSheetDialogFragment(idAddNamePlate, this)
            bottomSheetFilterDialogFragment.show(supportFragmentManager, "bottomSheetFrag")

        }

        binding.firstDropDown.setOnClickListener {
            if (binding.physicalContainer.visibility == View.VISIBLE) {
                binding.physicalContainer.visibility = View.GONE
                binding.firstArrowIv.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_down_24)

            } else {
                binding.physicalContainer.visibility = View.VISIBLE
                binding.firstArrowIv.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_up_24)
            }
            binding.secondConatinerParent.visibility = View.GONE
            binding.idSecondArrow.setBackgroundResource(com.fertail.istock.R.drawable.ic_baseline_keyboard_arrow_down_24)
            binding.observationParent.visibility = View.GONE
            binding.observationArrowIv.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_down_24)

        }

        binding.secondDropDown.setOnClickListener {
            if (binding.secondConatinerParent.visibility == View.VISIBLE) {
                binding.secondConatinerParent.visibility = View.GONE
                binding.idSecondArrow.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_down_24)

            } else {
                binding.secondConatinerParent.visibility = View.VISIBLE
                binding.idSecondArrow.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_up_24)

            }
            binding.physicalContainer.visibility = View.GONE
            binding.firstArrowIv.setBackgroundResource(com.fertail.istock.R.drawable.ic_baseline_keyboard_arrow_down_24)
            binding.observationParent.visibility = View.GONE
            binding.observationArrowIv.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_down_24)


        }


        binding.observationDropDown.setOnClickListener {
            if (binding.observationParent.visibility== View.VISIBLE){
                binding.observationParent.visibility = View.GONE
                binding.observationArrowIv.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_down_24)

            }else {
                binding.observationParent.visibility = View.VISIBLE
                binding.observationArrowIv.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_up_24)

            }
            binding.physicalContainer.visibility = View.GONE
            binding.firstArrowIv.setBackgroundResource(com.fertail.istock.R.drawable.ic_baseline_keyboard_arrow_down_24)
            binding.secondConatinerParent.visibility = View.GONE
            binding.idSecondArrow.setBackgroundResource(R.drawable.ic_baseline_keyboard_arrow_down_24)

        }


        binding.idNoune.setOnClickListener {
//                val tempList: List<AttributesItem> = mPVData.characteristics!!.filter { s -> s.definition != null }
//                if (tempList.isNotEmpty()) {
//                    CommonUtils.showAlertWithCancel(this, "Do you want to clear the list ?",
//                        object : CommonInterface {
//                            override fun btnPositiveSelected(dialog: DialogInterface) {
//                                dialog.dismiss()
//                                showBottomSheet()
//                            }
//                            override fun btnNegativeSelected(dialog: DialogInterface) {
//                                dialog.dismiss()
//                            }
//                        })
//                } else {
//                    showBottomSheet()
//                }

            showBottomSheet()
        }

        binding.idModifier.setOnClickListener {
            if (mPVData.noun.isNullOrEmpty()) {
                Toast.makeText(this, "Please select noun", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            getNounViewModel.getModifier(mPVData.noun ?: "").let {
                val tempList: ArrayList<AttributesItem> = ArrayList()
                it.let {
                    it.forEach {
                        val test = tempList.filter { s -> (s.modifier.equals(it.modifier)) }
                        if (test.isEmpty()) {
                            tempList.add(it)
                        }
                    }
                }

                var modalBottomSheet: ChooseModifierBottomsheet? = null

                modalBottomSheet =
                    ChooseModifierBottomsheet("Modifier", tempList, object : ItemSelectedForNoune {
                        override fun selectedItem(noun: String) {
                            mPVData.modifier = noun
                            binding.idModifier.text = noun
                            modalBottomSheet?.dismiss()

                            getNounViewModel.getAttributes(
                                mPVData.noun ?: "",
                                mPVData.modifier ?: ""
                            )

                        }
                    })

                modalBottomSheet?.show(
                    supportFragmentManager,
                    FunctionalLocationChooseBottomsheet.TAG
                )
            }
        }

    }

    private fun showBottomSheet() {
        nounList.let {
            var modalBottomSheet: ChooseNounBottomsheet? = null
            modalBottomSheet = ChooseNounBottomsheet("Noun", it, object : ItemSelectedForNoune {
                @RequiresApi(Build.VERSION_CODES.N)
                override fun selectedItem(noun: String) {
                    mPVData.noun = noun
                    mPVData.modifier = ""
                    if (mPVData.characteristics!=null){
                        mPVData.characteristics!!.clear()
                    }
                    updateData()
                    modalBottomSheet?.dismiss()
                }
            })

            modalBottomSheet.show(supportFragmentManager, FunctionalLocationChooseBottomsheet.TAG)
        }


    }

    override fun onResume() {
        super.onResume()
        if(CommonUtils.isConnectedToInternet(this)){
            binding.selectIv.setImageResource(R.drawable.select_icon)
        }else{
            binding.selectIv.setImageResource(R.drawable.non_select_icon)        }
    }




    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onNetworkChangeEvent(event: String) {
        if (event=="true") {
            binding.selectIv.setImageResource(R.drawable.select_icon)
            Toast.makeText(this,"You are online!",Toast.LENGTH_SHORT).show()
        } else {
            binding.selectIv.setImageResource(R.drawable.non_select_icon)
            Toast.makeText(this,"You are offline!",Toast.LENGTH_SHORT).show()
        }
    }


    @RequiresApi(Build.VERSION_CODES.N)
    private fun updateData() {
        binding.uniqueid.text = "Item Code: " + mPVData.sapcode
        binding.idNoune.text = mPVData.noun
        binding.idModifier.text = mPVData.modifier
        binding.shortDesEditTxt.setText(mPVData.materialDesc)
        binding.idLongDisc.setText(mPVData.longDescription)
        binding.remarkTxt.text= mPVData.stockRemark
        binding.idRemark.setText(mPVData.cRemarks)
        binding.oldTagId.text= mPVData.oldTagNo
        binding.sysValue.setText(mPVData.sysbal)

        loadMaterialImage()
        loadNamePlateImage()
        loadTagImage()
        loadPhysicalImage()
        loadBinImage()
        updateRecyclerView()

        mPVData.assetImages.namePlateText!!.forEach {
            if (binding.txtExtracted.text.toString().isEmpty()) {
                binding.txtExtracted.text = it
            } else {
                binding.txtExtracted.text = binding.txtExtracted.text.toString() + "\n" + it
            }
        }

        binding.shortDesEditTxt.addTextChangedListener(MyTextWatcher("shortDescription"))
        binding.idLongDisc.addTextChangedListener(MyTextWatcher("longDescription"))
        binding.sysValue.addTextChangedListener(MyTextWatcher("sysValue"))
        binding.remarkTxt.addTextChangedListener(MyTextWatcher("stockRemark"))
        binding.idRemark.addTextChangedListener(MyTextWatcher("phyRemark"))

    }



    class VendorWatcher(private val eachItem: Vendorsuppliers, val value:String):TextWatcher{
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        override fun afterTextChanged(s: Editable?) {
            if (value.equals("vendorName")){
                eachItem.vendorName=s.toString()

            }else if(value.equals("referenceNo")){
                eachItem.referenceNo=s.toString()
            }
            mPVData.vendorsuppliers!!.set(eachItem.id, eachItem)
        }
    }

    class MyTextWatcher(val type: String) : TextWatcher {
        override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

        override fun onTextChanged(txt_data: CharSequence?, p1: Int, p2: Int, p3: Int) {
            if (type.equals("shortDescription")){
                mPVData.materialDesc=txt_data.toString()
            }

            if (type.equals("longDescription")){
                mPVData.longDescription=txt_data.toString()
            }

            if (type.equals("sysValue")){
                mPVData.sysbal=txt_data.toString()
            }

            if (type.equals("binLocation")){
                mPVData.stroageBin=txt_data.toString()
            }


            if (type.equals("idPhyBal")) {
                mPVData.pysbal = txt_data.toString()
            }

            if (type.equals("stockRemark")){
                mPVData.stockRemark=txt_data.toString()
            }

            if (type.equals("phyRemark")){
                mPVData.cRemarks=txt_data.toString()
            }

            if (type.equals("idPhysicalObservation")) {
                mPVData.pysicalObservation = txt_data.toString()
            }

        }

        override fun afterTextChanged(p0: Editable?) {

        }

    }

    fun loadMaterialImage() {
        val horizontalLayoutManagaer =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcyMaterialImage.layoutManager = horizontalLayoutManagaer
        binding.rcyMaterialImage.adapter = CustomAdapter(mPVData.assetImages.assetImage, this)
    }

    fun loadPhysicalImage() {
        if (mPVData.assetImages.matImgs.isNotEmpty()){
            binding.addPhysicalImage.visibility=View.GONE
        }
        val horizontalLayoutManagaer =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcyPhysicalImage.layoutManager = horizontalLayoutManagaer
        binding.rcyPhysicalImage.adapter = CustomAdapter(mPVData.assetImages.matImgs, this)
    }

    fun loadBinImage() {
        if (mPVData.assetImages.newTagImage.isNotEmpty()){
            binding.addBinImage.visibility=View.GONE
        }
        val horizontalLayoutManagaer =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcyBinImage.layoutManager = horizontalLayoutManagaer
        binding.rcyBinImage.adapter = CustomAdapter(mPVData.assetImages.newTagImage, this)
    }


    fun loadNamePlateImage() {
        val horizontalLayoutManagaer =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcyNamePlate.layoutManager = horizontalLayoutManagaer
        binding.rcyNamePlate.adapter = CustomAdapter(
            mPVData.assetImages.nameplateImgs,
            this
        )
    }

    fun loadTagImage() {
        val horizontalLayoutManagaer =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.rcyOldTag.layoutManager = horizontalLayoutManagaer
        binding.rcyOldTag.adapter = CustomAdapter(
            mPVData.assetImages.oldTagImage!!,
            this
        )
    }


    override fun onBackPressed() {
//        if (isneedtoSave) {
//            iStockApplication.saveNonCompletedItem(mPVData)
//        }
        super.onBackPressed()
    }

    override fun optionChosen(action: String, from: String) {
        if (action.equals(CAMERATEXT)) {
            TedPermission.create()
                .setPermissionListener(object : PermissionListener {
                    override fun onPermissionGranted() {
                        capturePhoto()
                    }

                    override fun onPermissionDenied(deniedPermissions: List<String>) {}
                })
                .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                .setPermissions(
                    Manifest.permission.CAMERA)
                .check()
        }


        if (action.equals(GALLERYTEXT)) {
            openGallery()
        }

        mAction = from
        cameraorgallery = action
    }

    private fun openGallery() {
        val intent = Intent("android.intent.action.GET_CONTENT")
        intent.type = "image/*"

        activityLauncher.launch(intent)
//        startActivityForResult(intent, CHOOSE_PHOTO)
    }

    var capturedImage: File? = null

    private fun capturePhoto() {
        val tsLong = System.currentTimeMillis() / 1000
        val ts = tsLong.toString()

        capturedImage = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "iStock_$ts.jpg")
        if (capturedImage!!.exists()) {
            capturedImage!!.delete()
        }
        capturedImage!!.createNewFile()
        uri = if (Build.VERSION.SDK_INT >= 24) {
            FileProvider.getUriForFile(this, BuildConfig.APPLICATION_ID + ".provider", capturedImage!!)
        } else {
            Uri.fromFile(capturedImage)
        }

        val intent = Intent("android.media.action.IMAGE_CAPTURE")
        intent.putExtra(MediaStore.EXTRA_OUTPUT, uri)

        activityLauncher.launch(intent)
    }


    private fun getContactBitmapFromURI(context: Context, uri: Uri?): Bitmap? {
        try {
            if (uri != null) {
                if (cameraorgallery.equals(GALLERYTEXT)) {
                    val input = context.contentResolver.openInputStream(uri) ?: return null
                    val bitmap = BitmapFactory.decodeStream(input)
                    return bitmap
                }

                return CommonUtils.decodeFile(capturedImage!!.absolutePath)
            }

//
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
        return null
    }


    private fun addTextToImage(context: Context?, bitmap: Bitmap, companyName: String): Bitmap {

        // Create a mutable bitmap from the original to allow drawing
        val mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)

        // Create a Canvas to draw on the bitmap
        val canvas = Canvas(mutableBitmap)

        // Create a Paint object for drawing the text
        val paint = Paint()
        paint.color = Color.DKGRAY // Set text color (you can change to suit your needs)
        paint.textSize = 150f // Set text size
        paint.isAntiAlias = true // Smooth the edges of the text
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) // Set bold font

        // Get the date in "MM/yyyy" format
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentDate = dateFormat.format(Date())

        // The text to be drawn (company name + date)
        val textToDraw = "$companyName $currentDate"

        // Position: Calculate the position to draw the text in the bottom-right corner
        val xPos = mutableBitmap.width - paint.measureText(textToDraw) - 20f // 20px padding from the right
        val yPos = mutableBitmap.height - 50f // 50px padding from the bottom

        // Draw the text onto the canvas
        canvas.drawText(textToDraw, xPos, yPos, paint)

        return mutableBitmap // Return the modified bitmap with the text
    }

    private fun saveBitmapIntoSDCardImage(context: Context?, finalBitmap: Bitmap): File {

//        val tsLong = System.currentTimeMillis() / 1000
//        val ts = tsLong.toString()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentTime = Date()
        val ts = dateFormat.format(currentTime) // "yyyyMMdd_HHmmss" format

        val cw = ContextWrapper(iStockApplication.appController)
        val directory = cw.getDir("imageDir", Context.MODE_PRIVATE)
        val myDir = File(directory, "iStock_images")

        myDir.mkdirs()
        val file:File
        if (lastSelectedItem.isEmpty()){
            val fname = mPVData.sapcode + "_$ts" + ".png"
            file = File(myDir, fname)
        }else{
            val sanitizedItem = lastSelectedItem.replace("[^a-zA-Z0-9]".toRegex(), "_")
            val fname = mPVData.sapcode + "_$sanitizedItem" + "_$ts" + ".png"
            file = File(myDir, fname)
            lastSelectedItem=""
        }

        try {
            val out = FileOutputStream(file)
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            out.flush()
            out.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return file
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun observeViewModel() {
        viewModel.showSuccess.observe(this, Observer { countries ->
            countries?.let {
//                masterData = it
                updateData()
            }
        })
        viewModel.showError.observe(this, Observer { isError ->
            Toast.makeText(this, isError, Toast.LENGTH_SHORT).show()
            updateData()
        })

        viewModel.showLoading.observe(this, Observer { isLoading ->
            isLoading?.let {
                binding.progressbar.visibility = if (it) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        })

        fileUploadViewModel.showSuccess.observe(this, Observer { countries ->
            countries?.let {
                if (it.isNotEmpty()) {
                    when (mAction) {
                        addMaterialImage -> {
                            //todo change new
//                            mPVData.assetImages.matImgs.add(it)
                            mPVData.assetImages.assetImage.add(it)
                            loadMaterialImage()
                        }
                        cameraIvVendor->{
                            mPVData.assetImages.matImgs.add(it)
                            loadPhysicalImage()
                        }

                        cameraIvBinLocation->{
                            mPVData.assetImages.newTagImage.add(it)
                            loadBinImage()
                        }

                        tagImage->{
                            mPVData.assetImages.oldTagImage!!.add(it)
                            loadTagImage()
                        }

                        idAddNamePlate -> {
                            mPVData.assetImages.nameplateImgs.add(it)
                            loadNamePlateImage()
                        }
                    }
                    fileUploadViewModel.showSuccess.postValue("")
                }

            }
        })
        fileUploadViewModel.showError.observe(this, Observer { isError ->
            Toast.makeText(this, isError, Toast.LENGTH_SHORT).show()
        })
        fileUploadViewModel.showLoading.observe(this, Observer { isLoading ->
            isLoading?.let {
                binding.progressbar.visibility = if (it) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        })

        getNounViewModel.showSuccess.observe(this, Observer { countries ->
            countries?.let {
                if (it.isNotEmpty()) { }

            }
        })

        getNounViewModel.showSuccessModifier.observe(this, Observer { idModifier ->
            idModifier?.let {
            }
        })


        getNounViewModel.showSuccessAttributes.observe(this, Observer { idModifier ->
            idModifier?.let {
                if (it.isNotEmpty()) {
                        mPVData.characteristics!!.clear()
                        mPVData.characteristics!!.addAll(it)
                    updateRecyclerView()
                    getNounViewModel.showSuccessAttributes.postValue(ArrayList())
                }
            }
        })

        getNounViewModel.showError.observe(this, Observer { isError ->
            Toast.makeText(this, isError, Toast.LENGTH_SHORT).show()
        })

        getNounViewModel.showLoading.observe(this, Observer { isLoading ->
            isLoading?.let {
                binding.progressbar.visibility = if (it) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        })


    }

    var mAdapter = GenericRecyclerAdapter<Observations>()
    var mAdapterNew = GenericRecyclerAdapter<Vendorsuppliers>()
    var mAdapterBin = GenericRecyclerAdapter<DataObservations>()

    @RequiresApi(Build.VERSION_CODES.N)
    private fun updateRecyclerView() {
        mPVData.characteristics.let {
            if (it!=null){
                binding.idAttribute.layoutManager = LinearLayoutManager(this)
                binding.idAttribute.adapter = AttributesAdapter(it, "")
            }

        }
        updateObseData()
        updatevendorData()
        updateDataObservation()

        binding.idCharctersticContainer.isVisible = mPVData.observations.isNotEmpty()


        // -------------------------------vendor details flow code --------------------------------------

        mAdapterNew.listOfItems = mPVData.vendorsuppliers
        mAdapterNew.expressionViewHolderBinding={eachItem, viewBinding ->
            val view = viewBinding as VendorLayoutBinding
            if (eachItem.isLast == true) {
                view.remove.setBackgroundResource(R.drawable.add_button_icon)

            } else {
                view.remove.setBackgroundResource(R.drawable.ic_baseline_remove_circle_24)
            }

            view.idManufacturerName.text = eachItem.vendorType
            view.idNameEditTxt.setText(eachItem.vendorName)
            view.idRefFlag.text = eachItem.refFlag
            view.idRefNo.setText(eachItem.referenceNo)

            view.idManufacturerName.setOnClickListener {
                val conditions = arrayListOf(
                    "MANUFACTURER",
                    "SUPPLIER")

                var modalBottomSheet: ChooseSiteBottomSheetNew? = null
                modalBottomSheet = ChooseSiteBottomSheetNew(conditions,"vendorType",object : ItemSelectedForNoune {
                    override fun selectedItem(type: String) {
                        if (type.isNotEmpty()){
                            view.idManufacturerName.text=type
                            eachItem.vendorType = type
                            mPVData.vendorsuppliers?.set(eachItem.id, eachItem)

                        }
                        modalBottomSheet?.dismiss()
                    }
                })

                modalBottomSheet.show(supportFragmentManager, FunctionalLocationChooseBottomsheet.TAG)
            }

            view.idNameEditTxt.addTextChangedListener(VendorWatcher(eachItem, "vendorName"))
            view.idRefNo.addTextChangedListener(VendorWatcher(eachItem, "referenceNo"))

            view.idRefFlag.setOnClickListener {
                val conditions = arrayListOf(
                    "PART NUMBER",
                    "DRAWING NUMBER",
                    "SUPPLIER PART NUMBER",
                    "POSITION NUMBER",
                    "MODEL NUMBER",
                    "ALTERNATE PART NUMBER",
                    "DRAWING & POSITION NUMBER",
                    "REFERENCE NUMBER",
                    "SERIAL NUMBER",
                    "TAG NUMBER")

                var modalBottomSheet: ChooseSiteBottomSheetNew? = null
                modalBottomSheet = ChooseSiteBottomSheetNew(conditions,"vendorFlag",object : ItemSelectedForNoune {
                    override fun selectedItem(name: String) {
                        if (name.isNotEmpty()){
                            mPVData.vendorsuppliers
                            view.idRefFlag.text=name
                            eachItem.refFlag = name
                            mPVData.vendorsuppliers?.set(eachItem.id, eachItem)
                        }
                        modalBottomSheet?.dismiss()
                    }
                })

                modalBottomSheet!!.show(
                    supportFragmentManager,
                    FunctionalLocationChooseBottomsheet.TAG)

            }


            view.remove.setOnClickListener {
                if (eachItem.isLast) {
                    mPVData.vendorsuppliers!!.add(Vendorsuppliers())
                    view.horizontalView1.visibility=View.VISIBLE
                } else {
                    mPVData.vendorsuppliers!!.remove(eachItem)
                    view.horizontalView1.visibility=View.GONE
                }

                updatevendorData()
                mAdapterNew.listOfItems = mPVData.vendorsuppliers
            }

        }

        mAdapterNew.expressionOnCreateViewHolder = { viewGroup ->
            VendorLayoutBinding.inflate(LayoutInflater.from(viewGroup.context),
                viewGroup, false)
        }

        binding.recyclerViewVendor.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapterNew
        }


        // --------------------physical observation flow code--------------------------------------------

        val selectedObservations = mutableListOf<String>()
        mAdapter.listOfItems = mPVData.observations

        mAdapter.expressionViewHolderBinding = { eachItem, viewBinding ->
            val view = viewBinding as ItemPhysicslObsBinding
            if (eachItem.id == 0) {
                view.remove.setBackgroundResource(R.drawable.add_button_icon) // Add button for the first static position
            } else {
                // Show remove button for all other items
                view.remove.setBackgroundResource(R.drawable.ic_baseline_remove_circle_24)
                view.remove.isEnabled = true
                view.idPhysicalObservation.isEnabled = true
            }

            view.idNoOfItemExpired.setText(eachItem.qty)
            view.idPhysicalObservation.text = eachItem.observation

            view.idPhysicalObservation.setOnClickListener {
                    val conditions = arrayListOf(
                        "DAMAGED",
                        "CORRODED",
                        "NAME PLATE CLARITY",
                        "TECHNICALLY OBSOLETE",
                        "ALREADY USED",
                        "BROKEN",
                        "PASS THEIR SHELF LIFE",
                        "NOT AVAILABLE IN SAP BUT PHY AVAILABLE",
                        "SURPLUS",
                        "NOT PHYSICALLY AVAILABLE")

                    var modalBottomSheet: ChooseSiteBottomSheetNew? = null
                    modalBottomSheet = ChooseSiteBottomSheetNew(conditions,"physical",object : ItemSelectedForNoune {
                        override fun selectedItem(name: String) {
                            if (selectedObservations.contains(name)) {
                                Toast.makeText(this@VerificationDetailsNewActivity, "You already selected this item", Toast.LENGTH_SHORT).show()
                            } else {
                                if (eachItem.observation.isNotEmpty()) {
                                    selectedObservations.remove(eachItem.observation)
                                }
                                selectedObservations.add(name)
//                                lastSelectedItem = name // Update the last selected item
                                view.idPhysicalObservation.text = name
                                eachItem.observation = name
                                mPVData.observations[eachItem.id] = eachItem
                                modalBottomSheet?.dismiss()
                            }
                        }
                    })

                    modalBottomSheet!!.show(
                        supportFragmentManager,
                        FunctionalLocationChooseBottomsheet.TAG)
                }



            view.remove.setOnClickListener {
                if (eachItem.id == 0) {
                    // The first item is static, we can only add new items from this position
                    val newObservation = Observations().apply {
                        isLast = true
                        id = mPVData.observations.size // Ensure unique ID
                        qty = "" // Initialize quantity
                        observation = ""
                    }
                    mPVData.observations.add(newObservation) // Add new observation
                    Log.d("RecyclerView", "New observation added: ID=${newObservation.id}")
                } else {
                    // Handle removal for all other positions
                    val indexToRemove = mPVData.observations.indexOf(eachItem)
                    if (indexToRemove != -1) {
                        // Make sure we're not dealing with the first static item
                        if (eachItem.id != 0) {
                            val removedObservation = mPVData.observations[indexToRemove]
                            selectedObservations.remove(removedObservation.observation) // Remove from selected observations
                            mPVData.observations.removeAt(indexToRemove) // Remove the item from the list
                            Log.d("RecyclerView", "Item removed at position $indexToRemove")
                            // Check if the list becomes empty except for the first static item
                            if (mPVData.observations.size == 1) {
                                Log.d("RecyclerView", "Only the first static item remains")
                            }
                        }
                    }
                }

                updateObseData() // Update the dataset
                logObservationsState() // Log the state for debugging
                mAdapter.notifyDataSetChanged() // Refresh the view
            }


            view.idNoOfItemExpired.setOnFocusChangeListener { v, hasFocus ->
                if (!hasFocus) {
                    val index = mPVData.observations.indexOfFirst { it.id == eachItem.id }
                    if (index != -1) {
                        val newQty = (v as EditText).text.toString()
                        if (newQty.isNotEmpty()) {
                            mPVData.observations[index].qty = newQty
                            Log.d("Update Quantity", "Updating quantity for ID: ${eachItem.id} to $newQty")
                            if (!binding.recyclerViewPhyObs.isComputingLayout) {
                                mAdapter.notifyItemChanged(index)
                            }
                        }
                    }
                }
            }

            view.cameraIv.setOnClickListener {
                if (eachItem.observation==null || eachItem.observation.isEmpty()) {
                    Toast.makeText(this, "Please Select physical Observation", Toast.LENGTH_SHORT).show()
                } else {
                    lastSelectedItem = eachItem.observation // Set the last selected item to the current observation
                    val bottomSheetFilterDialogFragment = CustomBottomSheetDialogFragment(cameraIvVendor, this)
                    bottomSheetFilterDialogFragment.show(supportFragmentManager, "bottomSheetFrag")
//                    Toast.makeText(this, lastSelectedItem, Toast.LENGTH_SHORT).show()

                }
            }

            view.root.setOnClickListener {
                //Click item value is eachItem
            }
        }


        mAdapter.expressionOnCreateViewHolder = { viewGroup ->
            ItemPhysicslObsBinding.inflate(LayoutInflater.from(viewGroup.context),
                viewGroup, false)
        }
        //finally put the adapter to recyclerview
        binding.recyclerViewPhyObs.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }


        //--------------------------- Bin Location----------------------------------
        val selectedDataCollection = mutableListOf<String>()
        mAdapterBin.listOfItems = mPVData.dataCollection

        mAdapterBin.expressionViewHolderBinding = { eachItem, viewBinding ->
            val view = viewBinding as BinLocationLayoutBinding
            // Ensure the first position is static
            if (eachItem.id == 0) {
                view.remove.setBackgroundResource(R.drawable.add_button_icon) // Static add button
//                view.idNoOfItemExpired.isEnabled = false
//                view.idPhysicalObservation.isEnabled = false
            } else {
                // Show remove button and enable fields for all other items
                view.remove.setBackgroundResource(R.drawable.ic_baseline_remove_circle_24)
                view.remove.isEnabled = true
                view.idNoOfItemExpired.isEnabled = true
                view.idPhysicalObservation.isEnabled = true
            }

            // Bind data to the EditTexts
            view.idNoOfItemExpired.setText(eachItem.qty)
            view.idPhysicalObservation.setText(eachItem.observation)

            // Handle idNoOfItemExpired input
            view.idNoOfItemExpired.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) {
                    val newQty = view.idNoOfItemExpired.text.toString()
                    if (newQty.isNotEmpty()) {
                        eachItem.qty = newQty // Update the quantity in the model
                        if (eachItem.id < mPVData.dataCollection!!.size) {
                            mPVData.dataCollection!![eachItem.id] = eachItem
                        }
                        Log.d("Update Quantity", "Quantity updated for ID: ${eachItem.id} to $newQty")
                    }
                }
            }

            // Handle idPhysicalObservation input
            view.idPhysicalObservation.setOnFocusChangeListener { _, hasFocus ->
                if (!hasFocus) {
                    val newObservation = view.idPhysicalObservation.text.toString()
                    if (newObservation.isNotEmpty()) {
                        if (selectedDataCollection.contains(newObservation)) {
                            Toast.makeText(this@VerificationDetailsNewActivity, "You already selected this observation", Toast.LENGTH_SHORT).show()
                        } else {
                            // Update the observation in the model
                            if (!eachItem.observation.isNullOrEmpty()) {
                                selectedDataCollection.remove(eachItem.observation) // Remove the old observation
                            }
                            selectedDataCollection.add(newObservation) // Add the new observation
                            eachItem.observation = newObservation
                            if (eachItem.id < mPVData.dataCollection!!.size) {
                                mPVData.dataCollection!![eachItem.id] = eachItem
                            } // Update the data collection

                            Log.d("Update Observation", "Observation updated for ID: ${eachItem.id} to $newObservation")
                        }
                    }
                }
            }

            // TextWatcher for idNoOfItemExpired (optional)
            view.idNoOfItemExpired.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    // Optional: Handle logic during text changes if needed
                }

                override fun afterTextChanged(s: Editable?) {
                    // Handle actions after the text is changed
                }
            })

            // TextWatcher for idPhysicalObservation (optional)
            view.idPhysicalObservation.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    // Optional: Handle logic during text changes if needed
                }

                override fun afterTextChanged(s: Editable?) {
                    // Handle actions after the text is changed
                }
            })

            // Handle remove button click
            view.remove.setOnClickListener {
                if (eachItem.id == 0) {
                    // Add new observation for static item
                    val newObservation = DataObservations().apply {
                        isLast = true
                        id = mPVData.dataCollection!!.size // Ensure unique ID
                        qty = "" // Initialize quantity
                        observation = ""
                    }
                    mPVData.dataCollection!!.add(newObservation) // Add new observation
                    Log.d("RecyclerView", "New observation added: ID=${newObservation.id}")
                } else {
                    // Handle removal for all other positions
                    val indexToRemove = mPVData.dataCollection!!.indexOf(eachItem)
                    if (indexToRemove != -1) {
                        if (eachItem.id != 0) {
                            val removedObservation = mPVData.dataCollection!![indexToRemove]
                            selectedDataCollection.remove(removedObservation.observation) // Remove from selected observations
                            mPVData.dataCollection!!.removeAt(indexToRemove) // Remove the item from the list
                            Log.d("RecyclerView", "Item removed at position $indexToRemove")
                            if (mPVData.dataCollection!!.size == 1) {
                                Log.d("RecyclerView", "Only the first static item remains")
                            }
                        }
                    }
                }

                updateDataObservation() // Update the dataset
                logObservationsState() // Log the state for debugging
                mAdapterBin.notifyDataSetChanged() // Refresh the view
            }

            // Other onClickListeners and functionalities...


            view.cameraIv.setOnClickListener {
                if (eachItem.observation==null || eachItem.observation!!.isEmpty()) {
                    Toast.makeText(this, "Please Select Bin Location", Toast.LENGTH_SHORT).show()
                } else {
                    val bottomSheetFilterDialogFragment = CustomBottomSheetDialogFragment(cameraIvBinLocation, this)
                    bottomSheetFilterDialogFragment.show(supportFragmentManager, "bottomSheetFrag")

                }
            }

            view.root.setOnClickListener {
                //Click item value is eachItem
            }
        }

        mAdapterBin.expressionOnCreateViewHolder = { viewGroup ->
            BinLocationLayoutBinding.inflate(LayoutInflater.from(viewGroup.context), viewGroup, false)
        }

        binding.recyclerViewBinLocation.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapterBin
        }
    }


    private fun logObservationsState() {
        Log.d("Observations State", mPVData.observations.joinToString { "${it.id}: ${it.observation} (Qty: ${it.qty})" })
    }

    private fun updateObseData() {
        Log.d("Before Remove/Add", mPVData.observations.joinToString { "${it.observation} (Qty: ${it.qty})" })
        if (mPVData.observations.isEmpty()) {
            val attributesItem = Observations().apply {
                isLast = true
                id = 0
            }
            mPVData.observations.add(attributesItem)
        } else {
            val size = mPVData.observations.size
            for ((index, value) in mPVData.observations.withIndex()) {
                value.id = index
                value.isLast = index == (size - 1)
            }
        }
        Log.d("After Remove/Add", mPVData.observations.joinToString { "${it.observation} (Qty: ${it.qty})" })
    }



    private fun updateDataObservation() {
        Log.d("Before Remove/Add", mPVData.dataCollection!!.joinToString { "${it.observation} (Qty: ${it.qty})" })
        if (mPVData.dataCollection!!.isEmpty()) {
            val attributesItem = DataObservations().apply {
                isLast = true
                id = 0
            }
            mPVData.dataCollection!!.add(attributesItem)
        } else {
            val size = mPVData.dataCollection!!.size
            for ((index, value) in mPVData.dataCollection!!.withIndex()) {
                value.id = index
                value.isLast = index == (size - 1)
            }
        }
        Log.d("After Remove/Add", mPVData.dataCollection!!.joinToString { "${it.observation} (Qty: ${it.qty})" })
    }


    private fun updatevendorData() {
        if (mPVData.vendorsuppliers!=null){
            if (mPVData.vendorsuppliers!!.isEmpty()) {
                val attributesItem = Vendorsuppliers()
                attributesItem.isLast = true
                attributesItem.id = 0
                mPVData.vendorsuppliers!!.add(attributesItem)
            } else {
                val size = mPVData.vendorsuppliers!!.size
                for ((index, value) in mPVData.vendorsuppliers!!.withIndex()) {
                    value.id = index
                    value.isLast = index == (size - 1)
                }
            }
        }
    }

    private fun saveDataToLocal() {
        if (mPVData.assetImages.assetImage.isNullOrEmpty()) {
            CommonUtils.showAlert(this, "Please add at least one Material image")
            return
        }

        CommonUtils.showAlertWithCancel(
            this,
            "Item Saved successfully in local database",
            object : CommonInterface {
                @RequiresApi(Build.VERSION_CODES.O)
                override fun btnPositiveSelected(dialog: DialogInterface) {
                    val gson = Gson()
                    val myType = object : TypeToken<UserDetailsResponse>() {}.type
                    val userDetailsResponse = gson.fromJson<UserDetailsResponse>(
                        iStockApplication.appPreference.KEY_USER_DETAILS, myType)

                    val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
                    val currentDate = sdf.format(Date())
                    System.out.println(" C DATE is  $currentDate")

                    mPVData.isSaved = true
                    mPVData.mVerificateionDate = currentDate
                    mPVData.mVerifiedBy = userDetailsResponse.userid
                    mPVData.pVuser = PVuser().apply {
                        userId = userDetailsResponse.userid
                        name = userDetailsResponse.userName
                        updatedOn=currentDate
                    }

                    var i = 0
                    var id = -1

                    if (mPVData.statusReAssign.equals("CLF",ignoreCase = true)){
                        for (x in iStockApplication.bOMListModel.data) {
                            if (x.sapcode.equals(mPVData.sapcode)) {
                                id = i
                                break
                            }

                            i += 1
                        }

                        if (id != -1) {
                            iStockApplication.bOMListModel.data.removeAt(id)
                        }
                        iStockApplication.saveReAssign(iStockApplication.bOMListModel.data)
                        Toast.makeText(this@VerificationDetailsNewActivity,mPVData.statusReAssign,Toast.LENGTH_SHORT).show()

                    }else{
                        for (x in iStockApplication.pvDataModel.data) {
                            if (x.sapcode.equals(mPVData.sapcode)) {
                                id = i
                                break
                            }

                            i += 1
                        }

                        if (id != -1) {
                            iStockApplication.pvDataModel.data.removeAt(id)
                        }
                        iStockApplication.saveData(iStockApplication.pvDataModel.data)
                    }
                    iStockApplication.saveCompletedItem(mPVData)
                    isneedtoSave = false
                    dialog.dismiss()
                    finish()
                }

                override fun btnNegativeSelected(dialog: DialogInterface) {
                    dialog.dismiss()
                }
            })

    }


    private fun recognizeText(image: InputImage) {

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val result = recognizer.process(image)
            .addOnSuccessListener { visionText ->
                processTextBlock(visionText)
            }
            .addOnFailureListener { e ->
                Log.e("", "recognizeText addOnFailureListener==>> " + e.message)
            }
        // [END run_detector]
    }

    private fun processTextBlock(result: Text) {
        val resultText = result.text
        var tempText = ""

        for (block in result.textBlocks) {
            val blockText = block.text
            val blockCornerPoints = block.cornerPoints
            val blockFrame = block.boundingBox

            Log.e("", "processTextBlock blockText==>> $blockText")


            for (line in block.lines) {
                val lineText = line.text
                val lineCornerPoints = line.cornerPoints
                val lineFrame = line.boundingBox

                Log.e("", "processTextBlock lineText==>> $lineText")

                if (tempText.isEmpty()) {
                    tempText = lineText
                } else {
                    tempText = tempText + "\n" + lineText
                }

                for (element in line.elements) {
                    val elementText = element.text
                    val elementCornerPoints = element.cornerPoints
                    val elementFrame = element.boundingBox

                    Log.e("", "processTextBlock ==>> " + elementText)

                }
            }
        }

        if (mAction.equals(idAddNamePlate)) {
            mPVData.assetImages.namePlateText!!.add(tempText)
            binding.txtExtracted.text =
                binding.txtExtracted.text.toString().trim() + "\n" + tempText
        }

    }


    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this,
            arrayOf(Manifest.permission.RECORD_AUDIO),
            REQUEST_RECORD_AUDIO_PERMISSION)
    }


    private fun startSpeechRecognition(target: EditText){
        targetTextView = target
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,1)
        intent.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 30000) // Adjust this value
        intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 25000)
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to text")
        try {
            speechResultLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this@VerificationDetailsNewActivity, "Speech recognition not supported", Toast.LENGTH_SHORT).show()
        } catch (e: SecurityException) {
            Toast.makeText(this@VerificationDetailsNewActivity, "Permission denied", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(this@VerificationDetailsNewActivity, "Error: " + e.message, Toast.LENGTH_SHORT).show()
        }

    }


    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
        if (::speechRecognizer.isInitialized) {
            speechRecognizer.destroy()
        }
    }



}

interface ItemSelectedForNoune {
    fun selectedItem(noun: String)
}