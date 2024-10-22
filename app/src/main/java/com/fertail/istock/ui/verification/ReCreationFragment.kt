package com.fertail.istock.ui.verification

import android.Manifest
import android.content.DialogInterface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.*
import com.fertail.istock.activity.DashboardActivity
import com.fertail.istock.activity.VerificationDetailsMobileActivity
import com.fertail.istock.activity.VerificationDetailsNewActivity
import com.fertail.istock.commonApplication.CommonInterface
import com.fertail.istock.commonApplication.iStockApplication
import com.fertail.istock.databinding.FragmentRecreationBinding

import com.fertail.istock.model.*
import com.fertail.istock.ui.BaseFragment
import com.fertail.istock.ui.ReportClickListener
import com.fertail.istock.util.CommonUtils
import com.fertail.istock.util.SessionManager
import com.fertail.istock.view_model.PVDataViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.normal.TedPermission
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList


@AndroidEntryPoint
class ReCreationFragment  : BaseFragment(), ReportClickListener {
    private var _binding: FragmentRecreationBinding? = null
    private val binding get() = _binding!!
    lateinit var viewModel: PVDataViewModel
    private var data = ArrayList<PVData>()
    lateinit var adapter: VerificationReportAdapter
    var isMaterialSelected = true
    private lateinit var session: SessionManager
    var isLoading = false


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?): View {
        _binding = FragmentRecreationBinding.inflate(inflater, container, false)
        viewModel = ViewModelProvider(this)[PVDataViewModel::class.java]
        session = SessionManager(context!!)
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

//        viewModel.getReItems()
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        EventBus.getDefault().register(this)

        lifecycleScope.launchWhenStarted {
            viewModel.reSuccess.collect { countries ->
                countries.let {
                    iStockApplication.updateBOMList(ArrayList(it)).let { updatedList ->
                        print("data>>>>>>>>>>>>>>$updatedList")
                        data.clear()
                        data.addAll(updatedList)
                        initRecyclerView(data) // Initialize RecyclerView with the new data
                    }
                }
            }
        }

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


    private fun initRecyclerView(data: ArrayList<PVData>) {
        binding.helpRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.norecordFound.visibility = if (data.isEmpty()) {
            View.VISIBLE
        } else {
            View.GONE
        }
        adapter = VerificationReportAdapter(ArrayList(data.take(10)), this)

//        adapter=VerificationReportAdapter(data,this)
        binding.helpRecyclerView.adapter=adapter


        binding.helpRecyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)

                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount && firstVisibleItemPosition >= 0) {
                    loadMoreItems(data, totalItemCount)
                }
            }
        })
    }

    private fun loadMoreItems(data: ArrayList<PVData>, currentSize: Int) {
        val nextPage = currentSize / 10 + 1 // Calculate the next page number
        val startIndex = currentSize
        val endIndex = minOf(startIndex + 10, data.size) // Get the next 10 items or the rest of the items if less than 10 remain

        // Check if there are more items to load
        if (startIndex < data.size) {
            val newItems = data.subList(startIndex, endIndex)
            adapter.addItems(ArrayList(newItems)) // Add the new items to the adapter
        }
    }



    private fun initToolbor() {
        binding.toolbarVerification.toolbarTitle.text = resources.getText(R.string.menu_re_verification)
        binding.toolbarVerification.btnMenu.visibility = View.GONE
        binding.toolbarVerification.btnBack.visibility = View.VISIBLE
        binding.toolbarVerification.btnLogout.visibility = View.GONE
        binding.toolbarVerification.btnRefresh.visibility = View.GONE
        binding.toolbarVerification.btnSearch.visibility = View.GONE

        binding.toolbarVerification.btnBack.setOnClickListener {
            (activity as DashboardActivity?)?.backClicked()

        }

        binding.idClear.setOnClickListener {
            binding.idSearch.setText("")
            binding.idSearch.clearFocus()
            initRecyclerView(data)
        }

        binding.idSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun afterTextChanged(p0: Editable?) {
                if (p0 != null) {
                    if (p0.length == 0){
                        initRecyclerView(data)
                    }else{
                        val newItem: ArrayList<PVData> = ArrayList()
                        val newItem1 = data.filter { s ->
                            (s.itemcode?.contains(p0, true) == true
                                    || s.sapcode?.contains(p0, true) == true
                                    || s.materialDesc?.contains(p0, true) == true
                                    || s.stroageBin?.contains(p0, true) == true
                                    ||  s.dataCollection?.firstOrNull()?.observation?.contains(p0, true) == true
                                    || s.pvStatus?.contains(p0,true)==true)
                        }
                        newItem.addAll(newItem1)
                        initRecyclerView(newItem)
                    }
                }

            }

        })
    }

    override fun itemClicked(data: PVData) {
        if (data.action.isNullOrEmpty()) {
            TedPermission.create()
                .setPermissionListener(object : PermissionListener {
                    override fun onPermissionGranted() {
                        if (!isMaterialSelected) {
                            VerificationDetailsMobileActivity.start(requireContext(), data)
                        } else {
                            VerificationDetailsNewActivity.start(requireContext(), data,"reCreation")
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
                        for (x in iStockApplication.bOMListModel.data) {
                            if (x.sapcode.equals(data.sapcode)) {
                                id = i
                                break
                            }
                            i += 1
                        }

                        if (id != -1) {
                            iStockApplication.bOMListModel.data.removeAt(id)
                        }
                        iStockApplication.saveData(iStockApplication.bOMListModel.data)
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
//        viewModel.reSuccess.observe(viewLifecycleOwner, Observer { countries ->
//            countries.let {
//                    data.clear()
//                    data.addAll(it)
//                    initRecyclerView(data)
//                    print("data>>>>>>>>>>>>>>$data")
//            }
//        })


//        viewModel.reSuccess.observe(viewLifecycleOwner, Observer { countries ->
//            countries?.let {
//                iStockApplication.updateBOMList(it).let {
//                    print("data>>>>>>>>>>>>>>$it")
//                    data.clear()
//                    data.addAll(it)
//                    initRecyclerView(data)
//                }
//            }
//        })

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