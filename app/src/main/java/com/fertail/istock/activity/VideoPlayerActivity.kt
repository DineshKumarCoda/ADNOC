package com.fertail.istock.activity

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.MediaController
import com.fertail.istock.R
import com.fertail.istock.databinding.ActivityVideoPlayerBinding
import com.fertail.istock.ui.dataclass.CustomInterface

class VideoPlayerActivity : AppCompatActivity() {

    private lateinit var binding:ActivityVideoPlayerBinding
    var builder: AlertDialog.Builder? = null

    companion object {
        private var customInterface : CustomInterface? = null
        var position : Int? = null
        var mUri : Uri? = null
        var mUrl : String? = null

        fun start(caller: Context, param: CustomInterface, i: Int, url: String?){
            val intent = Intent(caller, VideoPlayerActivity::class.java)
            customInterface = param
            position =  i
            mUrl = url
            caller.startActivity(intent)
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityVideoPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        val videoUri = intent.getStringExtra("VIDEO_URI") ?: return

        Log.e("", "uploadUri==>> $mUrl")
        binding.videoView.setMediaController(MediaController(this))
        binding.videoView.setVideoURI(Uri.parse(mUrl))
        binding.videoView.requestFocus()
        binding.videoView.start()


        binding.delete.setOnClickListener {
            builder = AlertDialog.Builder(this)
            builder!!.setMessage("Do you want to delete this video ?")
                .setCancelable(false)
                .setPositiveButton("Yes") { dialog, id ->
                    ImageZoomActivity.customInterface!!.itemNeedToDelete(ImageZoomActivity.position!!)
                    finish()
                }
                .setNegativeButton("No") { dialog, id -> //  Action for 'NO' Button
                    dialog.cancel()
                }
            val alert = builder!!.create()
            alert.setTitle(resources.getString(R.string.app_name))
            alert.show()

        }

        binding.imgClose.setOnClickListener {
            finish()
        }
    }
}