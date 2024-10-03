package com.fertail.istock.ui.home

import android.Manifest
import android.app.ProgressDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.fertail.istock.*
import com.fertail.istock.activity.DashboardActivity
import com.fertail.istock.activity.LoginActivity
import com.fertail.istock.activity.QRScanningDetailActivity
import com.fertail.istock.amazonApi.S3Uploader
import com.fertail.istock.commonApplication.iStockApplication
import com.fertail.istock.databinding.FragmentHomeBinding
import com.fertail.istock.model.UserDetailsResponse
import com.fertail.istock.ui.ScannerActivity
import com.fertail.istock.ui.dataclass.actionSelected
import com.fertail.istock.util.CommonUtils
import com.fertail.istock.util.SessionManager
import com.fertail.istock.view_model.BOMListViewModel
import com.fertail.istock.view_model.GetNounViewModel
import com.fertail.istock.view_model.GetQRViewModel
import com.fertail.istock.view_model.LocalMasterViewModel
import com.fertail.istock.view_model.PVDataPagingViewModel
import com.fertail.istock.view_model.PVDataViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.normal.TedPermission
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


@AndroidEntryPoint
class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    lateinit var viewModel: LocalMasterViewModel
    private var s3uploaderObj: S3Uploader? = null
    lateinit var pvDataViewModel: PVDataViewModel
    lateinit var pagingViewModel : PVDataPagingViewModel
    lateinit var bomViewModel: BOMListViewModel
    private var hasStartedActivity = false
    private val qrViewModel: GetQRViewModel by viewModels()
    private val getNounViewModel: GetNounViewModel by viewModels()
    lateinit var session: SessionManager
    private var backPressedOnce = false
    private val backPressTimeout = 2000L // 2 seconds
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root


        s3uploaderObj = S3Uploader(requireContext())
        session=SessionManager(context!!)
        progressDialog = ProgressDialog(requireActivity())
        viewModel = ViewModelProvider(this)[LocalMasterViewModel::class.java]
        pvDataViewModel = ViewModelProvider(this)[PVDataViewModel::class.java]
        bomViewModel = ViewModelProvider(this)[BOMListViewModel::class.java]
        pagingViewModel = ViewModelProvider(this)[PVDataPagingViewModel::class.java]
        binding.toolbarHome.idDownLoad!!.visibility=View.VISIBLE

        pvDataViewModel.getReItems()

        updateData()
        observeViewModel()
        observePagingViewModel()
        initToolbar()
        initViewClick()
        return root
    }


    private var progressDialog : ProgressDialog? = null
    private fun observePagingViewModel() {
        pagingViewModel.showError.observe(this, Observer { isError ->
            Toast.makeText(requireActivity(), isError, Toast.LENGTH_SHORT).show()
        })

        pagingViewModel.showLoading.observe(this, Observer { progress ->
            if (progress == -1){
                progressDialog?.dismiss()
                return@Observer
            }

            if (progressDialog?.isShowing == false){
                progressDialog?.setMessage("Downloading...")
                progressDialog?.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL)
                progressDialog?.max = 100 // Set the maximum progress value
                progressDialog?.show()
            }

            progressDialog?.progress = progress.toInt()

            if (progress >= 100){
                progressDialog?.dismiss()
                return@Observer
            }

        })

    }


    private fun updateData() {
        binding.toolbarHome.idDownLoad!!.setOnClickListener {
            if (iStockApplication.appPreference.KEY_PVData_Count==124807){
                Toast.makeText(context,"Already Downloaded All The Items!!",Toast.LENGTH_SHORT).show()
            }else{
                pagingViewModel.getPVDataFromServer()
                binding.toolbarHome.idDownLoad!!.visibility=View.VISIBLE
            }
        }



        val gson = Gson()
        val myType = object : TypeToken<UserDetailsResponse>() {}.type
        val userDetailsResponse = gson.fromJson<UserDetailsResponse>(iStockApplication.appPreference.KEY_USER_DETAILS, myType)

        try {
            binding.title.text = "Hello, " + userDetailsResponse.firstName + " " + userDetailsResponse.lastName + "!"

        }catch (e:Exception){
            e.printStackTrace()
        }

        val pendingItem =iStockApplication.appPreference.KEY_PVData_Count
        val newItem = iStockApplication.pvDataModel.data.filter { s -> (s.isNewOne) }.size
        val completedItem = iStockApplication.pvDataCompletedModel.data.size
        val totalsize = pendingItem + completedItem

        binding.assignedItem.text =pendingItem.toString()
        binding.completedItem.text =iStockApplication.bOMListModel.data.size.toString()
        binding.newItem.text = iStockApplication.pvDataModel.data.size.toString()
        binding.pendingItem.text = pendingItem.toString()

    }


    private fun initViewClick() {
        binding.lnrAssignedItem.setOnClickListener {
            binding.physicalverification.post {
                binding.physicalverification.performClick()
            }
        }

        binding.lnrPendingItem.setOnClickListener {
            binding.physicalverification.post {
                binding.physicalverification.performClick()
            }
        }

        binding.lnrCompletedItem.setOnClickListener {
            binding.idSyncUp.post {
                binding.idSyncUp.performClick()
            }
        }

        binding.homeProfile.setOnClickListener {
            navigateWithBottomNavUpdate(R.id.action_nav_profile)
        }

        binding.physicalverification.setOnClickListener {
            navigateWithBottomNavUpdate(R.id.action_nav_verification)

        }
        binding.lnrNewlyClosedItem.setOnClickListener{
            navigateWithBottomNavUpdate(R.id.action_nav_new)

        }

        binding.lnrCompletedItem.setOnClickListener {
            navigateWithBottomNavUpdate(R.id.action_nav_re_new)
        }


        binding.homeReport.setOnClickListener {
            navigateWithBottomNavUpdate(R.id.action_nav_report)
        }

        binding.idSyncUp.setOnClickListener {
            navigateWithBottomNavUpdate(R.id.action_nav_report_list)
        }

        binding.idDownload.setOnClickListener {
            TedPermission.create()
                .setPermissionListener(object : PermissionListener {
                    override fun onPermissionGranted() {
                        ScannerActivity.start(requireContext(), object : actionSelected {
                            override fun optionChosen(action: String, from: String) {
                                qrViewModel.getQRData(action)
                            }
                        })
                    }
                    override fun onPermissionDenied(deniedPermissions: List<String>) {}
                })
                .setDeniedMessage("If you reject permission,you can not use this service\n\nPlease turn on permissions at [Setting] > [Permission]")
                .setPermissions(
                    Manifest.permission.CAMERA,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION)
                .check()

        }

        binding.homeHelp.setOnClickListener {
            navigateWithBottomNavUpdate(R.id.action_nav_stock_help)
        }

        binding.toolbarHome.btnLogout.setOnClickListener {
            CommonUtils.showLogotPopup(requireContext())
        }

        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner,object :
            OnBackPressedCallback(true){
            override fun handleOnBackPressed() {
                if (backPressedOnce) {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Exit")
                        .setMessage("Do you really want to exit?")
                        .setPositiveButton("Yes") { dialog, _ ->
                            if(iStockApplication.pvDataCompletedModel.data.isNotEmpty()) {
                                context?.let {
                                    CommonUtils.showAlert(it, "Please upload all completed item before you logout")
                                }
                                return@setPositiveButton
                            }else{
                                iStockApplication.appPreference.clearLoginId()
                                LoginActivity.start(requireContext())
                            }
                            dialog.dismiss()
                        }
                        .setNegativeButton("No") { dialog, _ ->
                            dialog.dismiss() // Dismiss the dialog and stay in the current fragment
                        }
                        .show()
                } else {
                    backPressedOnce = true
                    Toast.makeText(requireContext(), "Press back again to exit", Toast.LENGTH_SHORT).show()
                    Handler(Looper.getMainLooper()).postDelayed({
                        backPressedOnce = false
                    }, backPressTimeout)
                }
            }
        })

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        EventBus.getDefault().register(this)

    }




    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onNetworkChangeEvent(event: String) {
        if (event=="true") {
            binding.toolbarHome.selectIv!!.setImageResource(R.drawable.select_icon)
            Toast.makeText(requireContext(),"You are online!", Toast.LENGTH_SHORT).show()
        } else {
            binding.toolbarHome.selectIv!!.setImageResource(R.drawable.non_select_icon)
            Toast.makeText(requireContext(),"You are offline!", Toast.LENGTH_SHORT).show()
        }
    }



    private fun initToolbar() {
        binding.toolbarHome.btnMenu.setOnClickListener {
            (activity as DashboardActivity?)?.openDrawer()
        }
    }

    override fun onResume() {
        super.onResume()
        if(CommonUtils.isConnectedToInternet(requireContext())){
            binding.toolbarHome.selectIv!!.setImageResource(R.drawable.select_icon)
        }else{
            binding.toolbarHome.selectIv!!.setImageResource(R.drawable.non_select_icon)
        }
        hasStartedActivity=false
    }


    override fun onDestroyView() {
        super.onDestroyView()
        EventBus.getDefault().unregister(this)
        _binding = null
    }

    private fun observeViewModel() {

        getNounViewModel.showError.observe(this, Observer { isError ->
            Toast.makeText(requireActivity(), isError, Toast.LENGTH_SHORT).show()
        })

        getNounViewModel.showLoading.observe(this, Observer { isLoading ->
            if (isLoading){
//                binding.progressbar.visibility = View.VISIBLE
            }else{
                if (iStockApplication.appPreference.LocationHierarchy == "") {
//                    getNounViewModel.getAllLocationHierarchy()
                }else if (iStockApplication.appPreference.AssetTypeMaster == "") {
//                    getNounViewModel.getAllClasificationHierarchy()
                }else if (iStockApplication.appPreference.KEY_All_Master == "") {
                    getNounViewModel.getAllMasterDetail()
                }else{
                    binding.progressbar.visibility = View.GONE
                }
            }
        })



        qrViewModel.showSuccess.observe(viewLifecycleOwner, Observer { countries ->
            countries?.let {
                if (!hasStartedActivity) {
                    QRScanningDetailActivity.start(requireContext(), it)
                    hasStartedActivity = true
                }
                qrViewModel.showSuccess.value = null
            }
        })


        qrViewModel.showError.observe(viewLifecycleOwner, Observer { isError ->
            Toast.makeText(requireContext(), isError, Toast.LENGTH_SHORT).show()
        })

        qrViewModel.showLoading.observe(viewLifecycleOwner, Observer { isLoading ->
            isLoading?.let {
                binding.progressbar.visibility = if (it) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        })


        viewModel.localMasterResponse.observe(viewLifecycleOwner, Observer { countries ->
            countries?.let {
            }
        })
        viewModel.localMasterError.observe(viewLifecycleOwner, Observer { isError ->
            Toast.makeText(requireContext(), isError, Toast.LENGTH_SHORT).show()
        })
        viewModel.loading.observe(viewLifecycleOwner, Observer { isLoading ->
            isLoading?.let {
//                binding.progressbar.visibility = if (it) { View.VISIBLE }else { View.GONE }
            }
        })

        pvDataViewModel.showSuccess.observe(viewLifecycleOwner, Observer { countries ->
            countries?.let {
                iStockApplication.updatePVData(it).let {
                    print("data>>>>>>>>>>>>>>$it")
                    updateData()
                }
            }
        })


        pvDataViewModel.showError.observe(viewLifecycleOwner, Observer { isError ->
            Toast.makeText(requireContext(), isError, Toast.LENGTH_SHORT).show()
        })

        lifecycleScope.launch {
            getNounViewModel.getAllDictionary().collectLatest {
                if (it.isEmpty()) {
                    getNounViewModel.getDictionary()
                }
            }
        }

        pvDataViewModel.showLoading.observe(viewLifecycleOwner, Observer { isLoading ->
            isLoading?.let {
                if (it){
                    binding.progressbar.visibility = View.VISIBLE
                }else{
                    binding.progressbar.visibility = View.GONE
                    lifecycleScope.launch {
                        getNounViewModel.getAllDictionary().collectLatest {
                            if (it.isEmpty()) {
                                getNounViewModel.getDictionary()
                            }
                        }
                    }
                }
            }
        })
    }

    private fun navigateWithBottomNavUpdate(actionId: Int) {
        findNavController().navigate(actionId)
        updateBottomNavigationView(actionId)
    }

    private fun updateBottomNavigationView(actionId: Int) {
        when (actionId) {
            R.id.nav_home -> {
                // If you're on the home fragment, select the corresponding item in BottomNavigationView
                // Assuming your BottomNavigationView has an ID like bottomNavView
                (activity as? DashboardActivity)?.binding?.appBarMain!!.includedMain.navigation.selectedItemId=R.id.nav_home
            }
            R.id.action_nav_verification -> {
                (activity as? DashboardActivity)?.binding?.appBarMain!!.includedMain.navigation.selectedItemId=R.id.nav_verification

            }
            R.id.action_nav_report -> {
                (activity as? DashboardActivity)?.binding?.appBarMain!!.includedMain.navigation.selectedItemId=R.id.nav_report

            }
            R.id.action_nav_report_list -> {
                (activity as? DashboardActivity)?.binding?.appBarMain!!.includedMain.navigation.selectedItemId=R.id.nav_report_list

            }
            R.id.action_nav_stock_help -> {
                (activity as? DashboardActivity)?.binding?.appBarMain!!.includedMain.navigation.selectedItemId=R.id.nav_stock_help

            }

            R.id.action_nav_profile -> {
                (activity as? DashboardActivity)?.binding?.appBarMain!!.includedMain.navigation.selectedItemId=R.id.nav_profile

            }

        }
    }

}