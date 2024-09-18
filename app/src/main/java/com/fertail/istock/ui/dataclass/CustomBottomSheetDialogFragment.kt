package com.fertail.istock.ui.dataclass

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.fertail.istock.commonApplication.Constant
import com.fertail.istock.databinding.LayoutPersistentBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class CustomBottomSheetDialogFragment (val assets: String,val actionListener: actionSelected) : BottomSheetDialogFragment(),
    Constant {

    private var _binding: LayoutPersistentBottomSheetBinding? = null
    private val binding get() = _binding!!
    companion object {

        const val TAG = "CustomBottomSheetDialogFragment"

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?): View {
        _binding = LayoutPersistentBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)

        if (assets=="captureLeakageVideo" || assets=="captureTempratureVideo"){
            binding.tvTitle.text="Take Video"
            binding.tvSubtitle.text="Choose Gallery Video"
        }


        binding.tvTitle.setOnClickListener {
            if (assets=="captureLeakageVideo" || assets=="captureTempratureVideo"){
                actionListener.optionChosen(CAPTUREVIDEO, assets)
                dismiss()

            }else{
                actionListener.optionChosen(CAMERATEXT, assets)
                dismiss()
            }


        }

        binding.tvSubtitle.setOnClickListener {
            if (assets=="captureLeakageVideo" || assets=="captureTempratureVideo"){
                actionListener.optionChosen(UPLOADVIDEO, assets)
                dismiss()
            }else{
                actionListener.optionChosen(GALLERYTEXT, assets)
                dismiss()
            }

        }

    }


}

interface actionSelected {
    fun optionChosen(action : String , from : String)
}