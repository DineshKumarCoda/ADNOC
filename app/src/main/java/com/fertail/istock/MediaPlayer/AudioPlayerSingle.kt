package com.fertail.istock.MediaPlayer

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.widget.Button
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import com.fertail.istock.ImageZoomActivity
import com.fertail.istock.R
import com.fertail.istock.VideoPlayerActivity
import com.fertail.istock.ui.dataclass.CustomInterface

class AudioPlayerSingle : AppCompatActivity() {
    private lateinit var mediaPlayer: MediaPlayer
    private lateinit var runnable:Runnable
    private var handler: Handler = Handler()
    private var pause:Boolean = false
    private lateinit var playBtn: Button
    private lateinit var pauseBtn: Button
    private lateinit var stopBtn: Button
    private lateinit var seek_bar: SeekBar
    private lateinit var tv_pass: TextView
    private lateinit var tv_due: TextView
    private lateinit var imgClose:ImageButton
    private lateinit var delete:TextView
    private var diff:Int=0
    private var totalDurationInSeconds = 0
    var builder: AlertDialog.Builder? = null


    companion object {
        var customInterface : CustomInterface? = null
        var position : Int? = null
        var mUri : Uri? = null
        var mUrl : String? = null

        fun start(caller: Context, param: CustomInterface, i: Int, url: String?){
            val intent = Intent(caller, AudioPlayerSingle::class.java)
            customInterface = param
            position =  i
            mUrl = url
            caller.startActivity(intent)
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_audio_player_single)

        intiView()
        clickListener()
    }


    private fun intiView() {
        playBtn=findViewById(R.id.playBtn)
        pauseBtn=findViewById(R.id.pauseBtn)
        stopBtn=findViewById(R.id.stopBtn)
        seek_bar=findViewById(R.id.seek_bar)
        tv_pass=findViewById(R.id.tv_pass)
        tv_due=findViewById(R.id.tv_due)
        imgClose=findViewById(R.id.imgClose)
        delete=findViewById(R.id.delete)
    }

    private fun clickListener() {
        mediaPlayer = MediaPlayer.create(this,R.raw.ring)
        mediaPlayer.setOnPreparedListener {
            val totalDuration = mediaPlayer.duration
            totalDurationInSeconds = totalDuration / 1000
            tv_pass.text = "0 sec"
            tv_due.text = "$totalDurationInSeconds sec"
        }
        playerAction()


        imgClose.setOnClickListener {
            finish()
        }

        delete.setOnClickListener {
            builder = AlertDialog.Builder(this)
            builder!!.setMessage("Do you want to delete this Audio ?")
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
    }

    private fun playerAction(){
        playBtn.setOnClickListener{
            if(pause){
                mediaPlayer.seekTo(mediaPlayer.currentPosition)
                mediaPlayer.start()
                pause = false
            }else{
                mediaPlayer = MediaPlayer.create(applicationContext,R.raw.ring)
                mediaPlayer.start()
            }
            initializeSeekBar()
            playBtn.isEnabled = false
            pauseBtn.isEnabled = true
            stopBtn.isEnabled = true

            mediaPlayer.setOnCompletionListener {
                playBtn.isEnabled = true
                pauseBtn.isEnabled = false
                stopBtn.isEnabled = false
            }
        }
        pauseBtn.setOnClickListener {
            if(mediaPlayer.isPlaying){
                mediaPlayer.pause()
                pause = true
                playBtn.isEnabled = true
                pauseBtn.isEnabled = false
                stopBtn.isEnabled = true
            }
        }

        stopBtn.setOnClickListener{
            if(mediaPlayer.isPlaying || pause.equals(true)){
                pause = false
                seek_bar.setProgress(0)
                mediaPlayer.stop()
                mediaPlayer.reset()
                mediaPlayer.release()
                handler.removeCallbacks(runnable)
                playBtn.isEnabled = true
                pauseBtn.isEnabled = false
                stopBtn.isEnabled = false
                tv_pass.text = "0 sec"
                tv_due.text = "$totalDurationInSeconds sec"
            }
        }
        seek_bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, i: Int, b: Boolean) {
                if (b) {
                    mediaPlayer.seekTo(i * 1000)
                }
            }
            override fun onStartTrackingTouch(seekBar: SeekBar) {
            }

            override fun onStopTrackingTouch(seekBar: SeekBar) {
            }
        })
    }

    private fun initializeSeekBar(){
        seek_bar.max = mediaPlayer.seconds
        runnable = Runnable {
            seek_bar.progress = mediaPlayer.currentSeconds

            tv_pass.text = "${mediaPlayer.currentSeconds} sec"
            diff = mediaPlayer.seconds - mediaPlayer.currentSeconds
            tv_due.text = "$diff sec"

            handler.postDelayed(runnable, 1000)
        }
        handler.postDelayed(runnable, 1000)

    }
}



val MediaPlayer.seconds:Int
    get() {
        return this.duration / 1000
    }
val MediaPlayer.currentSeconds:Int
    get() {
        return this.currentPosition/1000
    }