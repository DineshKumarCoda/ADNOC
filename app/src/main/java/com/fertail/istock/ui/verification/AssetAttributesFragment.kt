package com.fertail.istock.ui.verification

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.fertail.istock.activity.VerificationDetailsActivity
import com.fertail.istock.databinding.FragmentEquipmentBinding
import com.fertail.istock.ui.BaseFragment

class AssetAttributesFragment : BaseFragment() {

    private var _binding: FragmentEquipmentBinding? = null
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentEquipmentBinding.inflate(inflater, container, false)

        updateData()
        return binding.root
    }

    private fun updateData() {
        binding.assetType.setText(VerificationDetailsActivity.mPVData.equipmentType)
        binding.assetMake.setText(VerificationDetailsActivity.mPVData.make)
        binding.assetModelNo.setText(VerificationDetailsActivity.mPVData.modelNo)
        binding.assetSerialNo.setText(VerificationDetailsActivity.mPVData.serialNo)
        binding.assetQuantity.setText(VerificationDetailsActivity.mPVData.quantity)
        binding.assetYearInstallation.setText(VerificationDetailsActivity.mPVData.yearOfInstall)



        binding.assetUnitOfMeasure.setText(VerificationDetailsActivity.mPVData.siteName)
        binding.assetPiping.setText(VerificationDetailsActivity.mPVData.siteName)
        binding.assetDisplacement.setText(VerificationDetailsActivity.mPVData.siteName)
        binding.assetAccuracy.setText(VerificationDetailsActivity.mPVData.siteName)
        binding.assetSize.setText(VerificationDetailsActivity.mPVData.siteName)
        binding.assetRating.setText(VerificationDetailsActivity.mPVData.siteName)
        binding.assetConfiguration.setText(VerificationDetailsActivity.mPVData.siteName)
        binding.assetCapacity.setText(VerificationDetailsActivity.mPVData.siteName) // need to know

    }


}