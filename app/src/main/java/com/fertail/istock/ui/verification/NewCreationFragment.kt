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
import com.fertail.istock.databinding.FragmentNewcreationBinding

import com.fertail.istock.databinding.FragmentVerificationBinding
import com.fertail.istock.model.*
import com.fertail.istock.pagingPvData.VerificationReportAdapterNew
import com.fertail.istock.ui.BaseFragment
import com.fertail.istock.ui.ReportClickListener
import com.fertail.istock.ui.bottomsheet.ChooseMassterBottomsheet
import com.fertail.istock.ui.bottomsheet.FunctionalLocationChooseBottomsheet
import com.fertail.istock.ui.verification.adapter.MainLoadStateAdapter
import com.fertail.istock.ui.verification.adapter.PagingAdapter
import com.fertail.istock.util.CommonUtils
import com.fertail.istock.util.SessionManager
import com.fertail.istock.view_model.GetAllMasterViewModel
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
class NewCreationFragment  : BaseFragment(), ReportClickListener {
    private var _binding: FragmentNewcreationBinding? = null
    private val binding get() = _binding!!
    lateinit var viewModel: PVDataViewModel
    private var data = ArrayList<PVData>()
    lateinit var adapter: VerificationReportAdapter
    private var btnClicked = false
    var isMaterialSelected = true
    private lateinit var session: SessionManager



    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?): View {
        _binding = FragmentNewcreationBinding.inflate(inflater, container, false)

        viewModel = ViewModelProvider(this)[PVDataViewModel::class.java]
        session = SessionManager(context!!)
        data=iStockApplication.pvDataModel.data
        initRecyclerView(data)
        initToolbor()
        observeViewModel()
        return binding.root
    }


    override fun onResume() {
        super.onResume()
        if (CommonUtils.isConnectedToInternet(requireContext())) {
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.select_icon)
        } else {
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.non_select_icon)
        }
        refreshData()
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        EventBus.getDefault().register(this)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        EventBus.getDefault().unregister(this)
    }

    private fun refreshData() {
        adapter.notifyDataSetChanged()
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




    private fun initRecyclerView(data: ArrayList<PVData>) {
        binding.helpRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.norecordFound.visibility = if (data.isEmpty()) {
            View.VISIBLE
        } else {
            View.GONE
        }
        adapter=VerificationReportAdapter(data,this)
        binding.helpRecyclerView.adapter=adapter

    }

    private fun initToolbor() {
        binding.toolbarVerification.toolbarTitle.text = resources.getText(R.string.menu_New_verification)
        binding.toolbarVerification.btnMenu.visibility = View.GONE
        binding.toolbarVerification.btnBack.visibility = View.VISIBLE
        binding.toolbarVerification.btnLogout.visibility = View.GONE
        binding.toolbarVerification.btnRefresh.visibility = View.GONE
        binding.toolbarVerification.btnSearch.visibility = View.GONE

        binding.toolbarVerification.btnBack.setOnClickListener {
            (activity as DashboardActivity?)?.backClicked()

        }

        binding.addnew.setOnClickListener {
            btnClicked = true
            viewModel.getCurrentLoc()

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
                            VerificationDetailsNewActivity.start(requireContext(), data)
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

//                        data.remarks = "Asset Not Available"
                        data.isSaved = true
                        data.mVerificateionDate = currentDate
                        data.mVerifiedBy = userDetailsResponse.userid

                        var i = 0
                        var id = -1
                        for (x in iStockApplication.pvDataModel.data) {
                            if (x.sapcode.equals(data.sapcode)) {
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

                    }

                    override fun btnNegativeSelected(dialog: DialogInterface) {
                        dialog.dismiss()
                    }

                })
        }

    }


    private fun observeViewModel() {
            viewModel.getCurrentLocSuccess.observe(viewLifecycleOwner, Observer { countries ->
                countries?.let {
                    if (btnClicked) {
                        val gson = Gson()
                        val myType = object : TypeToken<UserDetailsResponse>() {}.type
                        val userDetailsResponse = gson.fromJson<UserDetailsResponse>(
                            iStockApplication.appPreference.KEY_USER_DETAILS,
                            myType
                        )

                        val updatedCountries = it.map { country ->
                            country.apply {
                                lanId = "1" // Set lanId = 1 for new items
                                sapcode =generateRandomItemCode()
                                assetNo = System.currentTimeMillis().toString()
                                pVuser = PVuser().apply {
                                    userId = userDetailsResponse.userid
                                    name = userDetailsResponse.userName
                                }
                                assetImages = AssetImages()
                                assetCondition = AssetCondition()
                                gIS = GIS()
                                assetBuilding = AssetBuilding()
                            }

                        }
                        iStockApplication.updatePVData(ArrayList(updatedCountries)).let {
                            data.clear()
                            data.addAll(it)
                            initRecyclerView(data)
                        }
                        btnClicked = false
                    }

                }
            })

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

    private fun generateRandomItemCode(): String {
        val random = Random()
        val randomNumber = random.nextInt(90000) + 10000 // Generate a random number between 10000 and 99999
        return "New$randomNumber" // Return the item code with the "New" prefix
    }

}