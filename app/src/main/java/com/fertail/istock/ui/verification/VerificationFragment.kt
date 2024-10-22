package com.fertail.istock.ui.verification

import android.Manifest
import android.content.DialogInterface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.*
import com.fertail.istock.activity.DashboardActivity
import com.fertail.istock.activity.ItemSelectedForNoune
import com.fertail.istock.activity.VerificationDetailsMobileActivity
import com.fertail.istock.activity.VerificationDetailsNewActivity
import com.fertail.istock.commonApplication.CommonInterface
import com.fertail.istock.commonApplication.iStockApplication

import com.fertail.istock.databinding.FragmentVerificationBinding
import com.fertail.istock.model.*
import com.fertail.istock.pagingPvData.VerificationReportAdapterNew
import com.fertail.istock.ui.BaseFragment
import com.fertail.istock.ui.ReportClickListener
import com.fertail.istock.ui.ScannerActivity
import com.fertail.istock.ui.bottomsheet.ChooseMassterBottomsheet
import com.fertail.istock.ui.bottomsheet.FunctionalLocationChooseBottomsheet
import com.fertail.istock.ui.dataclass.actionSelected
import com.fertail.istock.ui.verification.adapter.MainLoadStateAdapter
import com.fertail.istock.ui.verification.adapter.PagingAdapter
import com.fertail.istock.util.CommonUtils
import com.fertail.istock.util.SessionManager
import com.fertail.istock.view_model.GetAllMasterViewModel
import com.fertail.istock.view_model.PVDataPagingViewModel
import com.fertail.istock.view_model.PVDataViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.normal.TedPermission
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import kotlin.collections.ArrayList


@AndroidEntryPoint
class VerificationFragment  : BaseFragment(), ReportClickListener {
    private var _binding: FragmentVerificationBinding? = null
    private val binding get() = _binding!!
    lateinit var viewModel: PVDataViewModel
    lateinit var viewModelDb: PVDataPagingViewModel
    private val masterViewModel: GetAllMasterViewModel by viewModels()
    private val data = ArrayList<PVData>()
    lateinit var adapter: VerificationReportAdapter
    private var btnClicked = false
    var isMaterialSelected = true
    lateinit var session: SessionManager
    private val CHUNK_SIZE = 500
    private var currentPageNew = 0
    private var isLoadingNew = false


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?): View {
        _binding = FragmentVerificationBinding.inflate(inflater, container, false)

        viewModel = ViewModelProvider(this)[PVDataViewModel::class.java]
        viewModelDb = ViewModelProvider(this)[PVDataPagingViewModel::class.java]
        session = SessionManager(context!!)

        initToolbor()
        observeViewModel()
        initViewClick()
        btnAddNew(true)
//        initRecyclerView(data)
        initRecyclerView()
        return binding.root
    }


    override fun onResume() {
        super.onResume()
        if (CommonUtils.isConnectedToInternet(requireContext())) {
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.select_icon)
        } else {
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.non_select_icon)
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        EventBus.getDefault().register(this)
        initRecyclerView()

    }

    override fun onDestroyView() {
        super.onDestroyView()
        EventBus.getDefault().unregister(this)
    }


    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onNetworkChangeEvent(event: String) {
        if (event == "true") {
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.select_icon)
            Toast.makeText(requireContext(), "You are online!", Toast.LENGTH_SHORT).show()
        } else {
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.non_select_icon)
            Toast.makeText(requireContext(), "You are offline!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun initViewClick() {
        binding.idFarID.setOnClickListener {
            if (iStockApplication.appPreference.KEY_All_Master.equals("")) {
                masterViewModel.getAllMaster()
            } else {
                var modalBottomSheet: ChooseMassterBottomsheet? = null
                modalBottomSheet = ChooseMassterBottomsheet(object : ItemSelectedForNoune {
                    override fun selectedItem(noun: String) {
                        val splittedArray = noun.split("##")
                        binding.idFarID.text = splittedArray[0]
                        binding.idRegion.text = splittedArray[1]
                        val newItem: ArrayList<PVData> = ArrayList()
                        val newItem1 = data.filter { s ->
                            (s.fixedAssetNo?.contains(splittedArray[0], true) == true)
                        }
                        newItem.addAll(newItem1)
//                        initRecyclerView(newItem)
                        modalBottomSheet?.dismiss()
                    }
                })

                modalBottomSheet.show(
                    childFragmentManager,
                    FunctionalLocationChooseBottomsheet.TAG
                )
            }
        }

        binding.idMaterialListImage.setOnClickListener {
            binding.idMaterialList.post {
                binding.idMaterialList.performClick()
            }
        }

        binding.idEquipmentList.setOnClickListener {
            binding.idMaterialListImage.setBackgroundResource(R.drawable.ic_unselected_circle)
            binding.idEqupmentListImage.setBackgroundResource(R.drawable.ic_selected_circle)
            isMaterialSelected = false
            btnAddNew(false)
//            initRecyclerView(data)
        }

        binding.idEqupmentListImage.setOnClickListener {
            binding.idEquipmentList.post {
                binding.idEquipmentList.performClick()
            }
        }

        binding.idMaterialList.setOnClickListener {
            binding.idMaterialListImage.setBackgroundResource(R.drawable.ic_selected_circle)
            binding.idEqupmentListImage.setBackgroundResource(R.drawable.ic_unselected_circle)
            isMaterialSelected = true
            btnAddNew(true)
//            initRecyclerView(data)
        }

        binding.idClear.setOnClickListener {
            binding.idSearch.setText("")
            binding.idSearch.clearFocus()
//            initRecyclerView(data)
        }


        binding.newTagScannerMaterial.setOnClickListener {
            TedPermission.create()
                .setPermissionListener(object : PermissionListener {
                    override fun onPermissionGranted() {
                        ScannerActivity.start(context!!, object : actionSelected {
                            override fun optionChosen(action: String, from: String) {
                                binding.idSearch.setText(action)
                            }
                        })
                    }

                    override fun onPermissionDenied(deniedPermissions: List<String>) {}
                })
                .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                .setPermissions(Manifest.permission.CAMERA)
                .check()
        }
    }

    private fun initRecyclerView() {
        binding.helpRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        val adapter = VerificationReportAdapterNew(this)
        binding.helpRecyclerView.adapter = adapter.withLoadStateFooter(MainLoadStateAdapter())

        binding.idSearch.addTextChangedListener(object :TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun afterTextChanged(p0: Editable?) {
                viewModelDb.setQueryText(p0.toString())
                adapter.refresh()
            }

        })


        lifecycleScope.launch {
            viewModelDb.data.collectLatest {
                adapter.submitData(it)
            }
        }
    }


    private fun btnAddNew(update: Boolean) {
        binding.addnew.setOnClickListener {
            btnClicked = true
//            viewModel.getCurrentLoc()

        }

    }


    private fun initToolbor() {
        binding.toolbarVerification.toolbarTitle.text =
            resources.getText(R.string.menu_physical_verification)
        binding.toolbarVerification.btnMenu.visibility = View.GONE
        binding.toolbarVerification.btnBack.visibility = View.VISIBLE
        binding.toolbarVerification.btnLogout.visibility = View.GONE
        binding.toolbarVerification.btnRefresh.visibility = View.GONE
        binding.toolbarVerification.btnSearch.visibility = View.GONE

        binding.toolbarVerification.btnBack.setOnClickListener {
            (activity as DashboardActivity?)?.backClicked()

        }

        binding.toolbarVerification.btnLogout.setOnClickListener {
            CommonUtils.showLogotPopup(requireContext())
        }

        binding.toolbarVerification.btnRefresh.setOnClickListener {
//            viewModel.getPVDataFromServer()
        }

    }

    override fun itemClicked(data: PVData) {
        if (data.action.isNullOrEmpty()) {
            TedPermission.create()
                .setPermissionListener(object : PermissionListener {
                    override fun onPermissionGranted() {
                        if (!isMaterialSelected) {
                            VerificationDetailsMobileActivity.start(requireContext(), data)
                        } else {
                            VerificationDetailsNewActivity.start(requireContext(), data,"Add")
                        }
                    }

                    override fun onPermissionDenied(deniedPermissions: List<String>) {}
                })
                .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                .setPermissions(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
                )
                .check()

        } else {
            CommonUtils.showAlertWithCancel(requireContext(), "Item marked as completed",
                object : CommonInterface {
                    override fun btnPositiveSelected(dialog: DialogInterface) {
                        val gson = Gson()
                        val myType = object : TypeToken<UserDetailsResponse>() {}.type
                        val userDetailsResponse = gson.fromJson<UserDetailsResponse>(
                            iStockApplication.appPreference.KEY_USER_DETAILS, myType
                        )


                        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ")
                        val currentDate = sdf.format(Date())
                        System.out.println(" C DATE is  $currentDate")

                        data.remarks = "Asset Not Available"
                        data.isSaved = true
                        data.mVerificateionDate = currentDate
                        data.mVerifiedBy = userDetailsResponse.userid

                        var i = 0
                        var id = -1
                        for (x in iStockApplication.pvDataModel.data) {
                            if (x.assetNo.equals(data.assetNo)) {
                                id = i
                                break
                            }
                            i += 1
                        }

                        if (id != -1) {
                            iStockApplication.pvDataModel.data.removeAt(id)
                        }

                        iStockApplication.saveData(iStockApplication.pvDataModel.data)
                        iStockApplication.saveCompletedItem(data)
                        dialog.dismiss()
//                        viewModel.getPVData()

                    }

                    override fun btnNegativeSelected(dialog: DialogInterface) {
                        dialog.dismiss()
                    }

                })
        }

    }


    private fun observeViewModel() {


        viewModel.showSuccess.observe(viewLifecycleOwner, Observer { countries ->
                countries?.let {
                    // Check if already loading
                    if (!isLoadingNew) {
                        isLoadingNew = true // Prevent duplicate loads
                        // Fetch the next chunk
                        val nextChunk = it.drop(currentPageNew * CHUNK_SIZE).take(CHUNK_SIZE)
                        // Update the data list
                        if (nextChunk.isNotEmpty()) {
                            data.addAll(nextChunk)
//                            initRecyclerView(data) // Notify the adapter with new data
                            print("data>>>>>>>>>>>>>>$data")
                            // Update the current page
                            currentPageNew++
                        }
                        isLoadingNew = false // Allow further loads

                    }
                }
            })

            lifecycleScope.launch {
                viewModelDb.getAllPvData().collectLatest {
                    initRecyclerView()
                }
            }

            viewModel.showError.observe(viewLifecycleOwner, Observer { isError ->
                Toast.makeText(requireContext(), isError, Toast.LENGTH_SHORT).show()
            })

            viewModel.showLoading.observe(viewLifecycleOwner, Observer { isLoading ->
                isLoading?.let {
                    binding.progressbar.visibility = if (it) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
            })
        }

    }