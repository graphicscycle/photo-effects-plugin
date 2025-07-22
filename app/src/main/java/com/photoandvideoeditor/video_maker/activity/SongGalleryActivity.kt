package com.photoandvideoeditor.video_maker.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ContentValues
import android.content.DialogInterface
import android.content.Intent
import android.content.res.ColorStateList
import android.media.MediaPlayer
import android.net.Uri
import android.os.AsyncTask
import android.os.Bundle
import android.os.Handler
import android.provider.MediaStore.Audio
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.DisplayMetrics
import android.util.Log
import android.util.SparseBooleanArray
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsoluteLayout
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

import com.photoandvideoeditor.MyApplication
import com.photoandvideoeditor.R
import com.photoandvideoeditor.utils.Helper
import com.photoandvideoeditor.utils.setSafetyPadding
import com.photoandvideoeditor.video_maker.model.MusicData
import com.photoandvideoeditor.video_maker.song.SeekTest
import com.photoandvideoeditor.video_maker.song.SoundFile
import com.photoandvideoeditor.video_maker.theme.util.FileUtils
import com.photoandvideoeditor.video_maker.theme.util.SongMetadataReader
import com.photoandvideoeditor.video_maker.theme.view.MarkerView
import com.photoandvideoeditor.video_maker.theme.view.WaveformView
import com.photoandvideoeditor.video_maker.util.Ads_Preference
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.io.PrintWriter
import java.util.Locale

class SongGalleryActivity : AppCompatActivity(), MarkerView.MarkerListener,
    WaveformView.WaveformListener {

//    private var _binding: ActivitySonggalleryBinding? = null
//    private val binding get() = _binding!!

    var isFromItemClick: Boolean = false
    var isPlaying: Boolean = false
    var mAdapter: MusicAdapter? = null
    var mArtist: String? = null
    var mCanSeekAccurately: Boolean = false
    var mDensity: Float = 0f
    var mEndMarker: MarkerView? = null
    var mEndPos: Int = 0
    var mEndText: TextView? = null
    var mEndVisible: Boolean = false
    var mExtension: String? = null
    var mFfwdButton: ImageView? = null
    var mFile: File? = null
    var mFilename: String = "record"
    var mFlingVelocity: Int = 0
    var mHandler: Handler? = null
    var mIsPlaying: Boolean = false
    var mKeyDown: Boolean = false
    var mLastDisplayedEndPos: Int = 0
    var mLastDisplayedStartPos: Int = 0
    var mLoadingKeepGoing: Boolean = false
    var mLoadingLastUpdateTime: Long = 0
    var mMarkerBottomOffset: Int = 0
    var mMarkerLeftInset: Int = 0
    var mMarkerRightInset: Int = 0
    var mMarkerTopOffset: Int = 0
    var mMaxPos: Int = 0
    var mpvmwsMusicData = mutableListOf<MusicData>()
    var musicFolderName = listOf<String>()
    var mMusicList: RecyclerView? = null
    var mMusicFolderList: RecyclerView? = null
    val mOffset: Int = 0
    val mOffsetGoal: Int = 0
    var mPlayButton: ImageView? = null
    var mPlayEndMsec: Int = 0
    var mPlayEndInitialMsec: Int = 60 * 1000
    var mPlayStartMsec: Int = 0
    var mPlayStartOffset: Int = 0
    var mPlayer: MediaPlayer? = null
    var loaderLay: LinearLayout? = null
    var emptyText: TextView? = null
    var mRecordingFilename: String? = null
    var mRecordingUri: Uri? = null
    var mRewindButton: ImageView? = null
    var mSoundFile: SoundFile? = null
    var mStartMarker: MarkerView? = null
    var mStartPos: Int = 0
    var mStartText: TextView? = null
    var mStartVisible: Boolean = false
    var mTimerRunnable: Runnable = Run1()
    var mTitle: String? = null
    var mTouchDragging: Boolean = false
    var mTouchInitialEndPos: Int = 0
    var mTouchInitialOffset: Int = 0
    var mTouchInitialStartPos: Int = 0
    var mTouchStart: Float = 0f
    var mWaveformTouchStartMsec: Long = 0
    lateinit var mPVMWSWaveformView: WaveformView
    var mWidth: Int = 0
    var backimgMusic: ImageView? = null
    var doneMusic: ImageView? = null
    var mZoomInButton: ImageButton? = null
    var selectedpvmwsMusicData: MusicData? = null
    var mZoomOutButton: ImageButton? = null
    var flagsong: Boolean = false
    lateinit var toolbarMusic: LinearLayout
    private val collection: Uri? = null
    var banner_container: FrameLayout? = null
    private var adView: AdView? = null
    private var audioEditor: AbsoluteLayout? = null
    private var zoomIn: TextView? = null
    private var zoomOut: TextView? = null

    //    private var rangeSeekBar: RangeSeekBarView? = null
    private var mClickedFlag: Boolean = false

    public override fun onCreate(savedInstanceState: Bundle?) {
//        window.setFlags(1024, 1024)
        super.onCreate(savedInstanceState)

        // Enable edge-to-edge display
        enableEdgeToEdge()
//        _binding = ActivitySonggalleryBinding.inflate(layoutInflater)
        setContentView(R.layout.activity_songgallery)
        this.setSafetyPadding(findViewById(R.id.mainLayout))

        audioEditor = findViewById(R.id.waveformParent)
        banner_container = findViewById(R.id.banner_container)
        if (!Helper.isPremium()) {
            banner_container!!.setVisibility(View.VISIBLE)
            banner_container!!.post(Runnable { loadBanner() })
        } else banner_container!!.setVisibility(View.GONE)
        mRecordingFilename = null
        mRecordingUri = null
        mPlayer = null
        mIsPlaying = false
        mSoundFile = null
        mKeyDown = false
        mHandler = Handler()

        loaderLay = findViewById(R.id.loaderLay)
        emptyText = findViewById(R.id.tv_empty_msg)

        bindView()
        val metrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(metrics)
        mDensity = metrics.density
        loadGui()
        init()


        toolbarMusic = findViewById<View>(R.id.toolbar_music) as LinearLayout
        setLay()
        mHandler!!.postDelayed(mTimerRunnable, 100)
    }


    fun setLay() {
        val paramsTop = LinearLayout.LayoutParams(
            resources.displayMetrics.widthPixels,
            resources.displayMetrics.heightPixels * 160 / 1920
        )
        toolbarMusic!!.layoutParams = paramsTop

        val paramsMenu = RelativeLayout.LayoutParams(
            resources.displayMetrics.widthPixels * 90 / 1080,
            resources.displayMetrics.heightPixels * 90 / 1920
        )
        backimgMusic!!.layoutParams = paramsMenu
        doneMusic!!.layoutParams = paramsMenu
    }


    fun bindView() {
        mMusicList = findViewById<View>(R.id.rvMusicList) as RecyclerView
        mMusicFolderList = findViewById<View>(R.id.rvMusicFolder) as RecyclerView
    }

    fun init() {
        LoadMusics().execute()
    }

    fun setUpMusicListAdapter() {
        mAdapter = MusicAdapter(mpvmwsMusicData)
        mMusicList!!.itemAnimator = DefaultItemAnimator()
        mMusicList!!.adapter = mAdapter

        audioEditor?.visibility = View.VISIBLE
        mStartMarker?.visibility = View.VISIBLE
        mEndMarker?.visibility = View.VISIBLE
    }

    fun setUpMusicFolderListAdapter() {
        mMusicFolderList!!.adapter = MusicFolderAdapter(musicFolderName)
    }

    val musicFiles: MutableList<MusicData>
        get() {
            val mpvmwsMusicData = mutableListOf<MusicData>()
            val mCursor = contentResolver.query(
                Audio.Media.EXTERNAL_CONTENT_URI,
                arrayOf("_id", "title", "_data", "_display_name", "duration"),
                "is_music != 0",
                null,
                "title ASC"
            )
            val trackId = mCursor!!.getColumnIndex("_id")
            val trackTitle = mCursor.getColumnIndex("title")
            val trackDisplayName = mCursor.getColumnIndex("_display_name")
            val trackData = mCursor.getColumnIndex("_data")
            val trackDuration = mCursor.getColumnIndex("duration")
            while (mCursor.moveToNext()) {
                val path = mCursor.getString(trackData)
                if (isAudioFile(path)) {
                    val musicData = MusicData()
                    musicData.trackId = mCursor.getLong(trackId)
                    musicData.trackTitle = mCursor.getString(trackTitle)
                    musicData.trackdata = path
                    musicData.trackDuration = mCursor.getLong(trackDuration)
                    musicData.trackDisplayName = mCursor.getString(trackDisplayName)
                    mpvmwsMusicData.add(musicData)
                }
            }
            Log.d("DDDDD", mpvmwsMusicData.size.toString() + "")
            return mpvmwsMusicData.toMutableList()
        }

    val musicFilesByFolder: Map<String, MutableList<MusicData>>
        get() {
            val folderMap = mutableMapOf<String, MutableList<MusicData>>()
            val mCursor = contentResolver.query(
                Audio.Media.EXTERNAL_CONTENT_URI,
                arrayOf("_id", "title", "_data", "_display_name", "duration"),
                null,//"is_music != 0",
                null,
                "title ASC"
            )

            val trackId = mCursor!!.getColumnIndex("_id")
            val trackTitle = mCursor.getColumnIndex("title")
            val trackDisplayName = mCursor.getColumnIndex("_display_name")
            val trackData = mCursor.getColumnIndex("_data")
            val trackDuration = mCursor.getColumnIndex("duration")

            while (mCursor.moveToNext()) {
                val path = mCursor.getString(trackData)
                if (isAudioFile(path)) {
                    val file = File(path)
                    val folderPath = file.parentFile?.name ?: "Unknown"

                    val musicData = MusicData()
                    musicData.trackId = mCursor.getLong(trackId)
                    musicData.trackTitle = mCursor.getString(trackTitle)
                    musicData.trackdata = path
                    musicData.trackDuration = mCursor.getLong(trackDuration)
                    musicData.trackDisplayName = mCursor.getString(trackDisplayName)

                    val list = folderMap.getOrPut(folderPath) { mutableListOf() }
                    list.add(musicData)
                }
            }
            mCursor.close()
            return folderMap
        }

    fun isAudioFile(path: String): Boolean {
        if (TextUtils.isEmpty(path)) {
            return false
        }
        return path.endsWith(".mp3")
    }

    override fun onStop() {
        super.onStop()
        onPlay(-1)
    }


    override fun onDestroy() {
        if (mPlayer != null && mPlayer!!.isPlaying) {
            mPlayer!!.stop()
            mPlayer!!.release()
        }
        mPlayer = null
        if (mRecordingFilename != null) {
            try {
                if (!File(mRecordingFilename).delete()) {
                    showFinalAlert(Exception(), R.string.delete_tmp_error)
                }
                contentResolver.delete(mRecordingUri!!, null, null)
            } catch (e: Exception) {
                showFinalAlert(e, R.string.delete_tmp_error)
            }
        }
        super.onDestroy()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode != 62) {
            return super.onKeyDown(keyCode, event)
        }
        Log.d("pos_tag", "onKeyDown: s:$mStartPos end: $mEndPos")

        onPlay(mStartPos)
        return true
    }

    override fun waveformDraw() {
        mWidth = mPVMWSWaveformView!!.measuredWidth
//        mWidth = mPVMWSWaveformView.max
        if (mOffsetGoal != mOffset && !mKeyDown) {
            updateDisplay()
        } else if (mIsPlaying) updateDisplay()
        else if (mFlingVelocity != 0) updateDisplay()
//        Log.d("pos_tag", "waveformDraw: s:$mStartPos end: $mEndPos")
    }

    override fun waveformTouchStart(x: Float) {
        if (x >= mStartPos && x <= mEndPos) {
            mTouchDragging = true
            mTouchStart = x
            mTouchInitialOffset = mOffset
            mFlingVelocity = 0
            mWaveformTouchStartMsec = System.currentTimeMillis()
        }
        Log.d("pos_tag", "waveformTouchStart: s:$mStartPos end: $mEndPos")
    }

    override fun waveformTouchMove(x: Float) {
//        mOffset = trap(((mTouchInitialOffset.toFloat()) + (mTouchStart - x)).toInt())
        Log.d("pos_tag", "waveformTouchMove: s:$mStartPos end: $mEndPos")

        updateDisplay()
    }

    override fun waveformTouchEnd() {
        mTouchDragging = false
//        mOffsetGoal = mOffset
        if (System.currentTimeMillis() - mWaveformTouchStartMsec < 300) {
            if (mIsPlaying) {
                val seekMsec =
                    mPVMWSWaveformView!!.pixelsToMillisecs((mTouchStart + (mOffset.toFloat())).toInt())
                if (seekMsec < mPlayStartMsec || seekMsec >= mPlayEndMsec) {
                    handlePause()
                    return
                } else {
                    mPlayer!!.seekTo(seekMsec - mPlayStartOffset)
                    return
                }
            }
            onPlay((mTouchStart + (mOffset.toFloat())).toInt())
        }
        Log.d("pos_tag", "waveformTouchEnd: s:$mStartPos end: $mEndPos")

    }

    override fun waveformFling(vx: Float) {
        mTouchDragging = false
//        mOffsetGoal = mOffset
        mFlingVelocity = (-vx).toInt()
        Log.d("pos_tag", "waveformFling: s:$mStartPos end: $mEndPos")

        updateDisplay()
    }

    override fun markerDraw() {
        //dosomething
    }

    override fun markerTouchStart(marker: MarkerView, x: Float) {
        mTouchDragging = true
        mTouchStart = x
        mTouchInitialStartPos = mStartPos
        mTouchInitialEndPos = mEndPos
        Log.d("pos_tag", "markerTouchStart: s:$mStartPos end: $mEndPos")
    }

    override fun markerTouchMove(marker: MarkerView, x: Float) {
        val delta = x - mTouchStart
        if (marker === mStartMarker) {
            mStartPos = trap(((mTouchInitialStartPos.toFloat()) + delta).toInt())
            mEndPos = trap(((mTouchInitialEndPos.toFloat()) + delta).toInt())
        } else {
            mEndPos = trap(((mTouchInitialEndPos.toFloat()) + delta).toInt())
            if (mEndPos < mStartPos) {
                mEndPos = mStartPos
            }
        }
        Log.d("pos_tag", "markerTouchMove: s:$mStartPos end: $mEndPos")
        updateDisplay()
    }

    override fun markerTouchEnd(marker: MarkerView) {
        Log.d("pos_tag", "markerTouchEnd:1 s:$mStartPos end: $mEndPos")
        val start = mPlayStartMsec
        mPlayStartMsec = mPVMWSWaveformView.pixelsToMillisecs(mStartPos)
        mPlayEndMsec = mPVMWSWaveformView.pixelsToMillisecs(mEndPos)

        if (start < mPlayStartMsec) {
            mIsPlaying = false
            onPlay(mStartPos)
        }

        mTouchDragging = false
        if (marker === mStartMarker) {
            setOffsetGoalStart()
        } else {
            setOffsetGoalEnd()
        }
        Log.d("pos_tag", "markerTouchEnd:2 s:$mStartPos end: $mEndPos")
    }

    override fun markerLeft(marker: MarkerView, velocity: Int) {
        mKeyDown = true
        Log.d("pos_tag", "markerLeft:1 s:$mStartPos end: $mEndPos")

        if (marker === mStartMarker) {
            val saveStart = mStartPos
            mStartPos = trap(mStartPos - velocity)
            mEndPos = trap(mEndPos - (saveStart - mStartPos))
            setOffsetGoalStart()
        }
        if (marker === mEndMarker) {
            if (mEndPos == mStartPos) {
                mStartPos = trap(mStartPos - velocity)
                mEndPos = mStartPos
            } else {
                mEndPos = trap(mEndPos - velocity)
            }
            setOffsetGoalEnd()
        }
        Log.d("pos_tag", "markerLeft:2 s:$mStartPos end: $mEndPos")

        updateDisplay()
    }

    override fun markerRight(marker: MarkerView, velocity: Int) {
        mKeyDown = true
        Log.d("pos_tag", "markerRight:1 s:$mStartPos end: $mEndPos")

        if (marker === mStartMarker) {
            val saveStart = mStartPos
            mStartPos += velocity
            if (mStartPos > mMaxPos) {
                mStartPos = mMaxPos
            }
            mEndPos += mStartPos - saveStart
            if (mEndPos > mMaxPos) {
                mEndPos = mMaxPos
            }
            setOffsetGoalStart()
        }
        if (marker === mEndMarker) {
            mEndPos += velocity
            if (mEndPos > mMaxPos) {
                mEndPos = mMaxPos
            }
            setOffsetGoalEnd()
        }
        Log.d("pos_tag", "markerRight:2 s:$mStartPos end: $mEndPos")

        updateDisplay()
    }

    override fun markerEnter(marker: MarkerView) {
        //dosomething
    }

    override fun markerKeyUp() {
        mKeyDown = false
        Log.d("pos_tag", "markerKeyUp: s:$mStartPos end: $mEndPos")

        updateDisplay()
    }

    override fun markerFocus(marker: MarkerView) {
        mKeyDown = false
        Log.d("pos_tag", "markerFocus: s:$mStartPos end: $mEndPos")

        if (marker === mStartMarker) {
            setOffsetGoalStartNoUpdate()
        } else {
            setOffsetGoalEndNoUpdate()
        }
        mHandler!!.postDelayed({ updateDisplay() }, 100)
    }

    fun loadGui() {
        mMarkerLeftInset = (46.0f * mDensity).toInt()
        mMarkerRightInset = (48.0f * mDensity).toInt()
        mMarkerTopOffset = (mDensity * 10.0f).toInt()
        mMarkerBottomOffset = (mDensity * 10.0f).toInt()
        mStartText = findViewById(R.id.starttext)
        mEndText = findViewById(R.id.endtext)
        mPlayButton = findViewById(R.id.play)
        mRewindButton = findViewById(R.id.rew)
        mFfwdButton = findViewById(R.id.ffwd)
        mPVMWSWaveformView = findViewById(R.id.waveform)
        mStartMarker = findViewById(R.id.startmarker)
        mEndMarker = findViewById(R.id.endmarker)
        backimgMusic = findViewById(R.id.backimgMusic)
        doneMusic = findViewById(R.id.doneMusic)
        zoomIn = findViewById(R.id.tv_zoom_in)
        zoomOut = findViewById(R.id.tv_zoom_out)
//        rangeSeekBar = findViewById(R.id.rangeSeekBar)

        val params3 = RelativeLayout.LayoutParams(
            resources.displayMetrics.widthPixels * 210 / 1080,
            resources.displayMetrics.heightPixels * 100 / 1920
        )
        params3.addRule(RelativeLayout.CENTER_IN_PARENT)
        mStartText?.setLayoutParams(params3)
        mEndText?.setLayoutParams(params3)

        val params31 = RelativeLayout.LayoutParams(
            resources.displayMetrics.widthPixels * 60 / 1080,
            resources.displayMetrics.heightPixels * 60 / 1920
        )
        params31.addRule(RelativeLayout.CENTER_IN_PARENT)
        mRewindButton?.setLayoutParams(params31)
        mFfwdButton?.setLayoutParams(params31)

        val params40 = RelativeLayout.LayoutParams(
            resources.displayMetrics.widthPixels * 94 / 1080,
            resources.displayMetrics.heightPixels * 94 / 1920
        )
        params40.addRule(RelativeLayout.CENTER_IN_PARENT)
        mPlayButton?.setLayoutParams(params40)

        mStartText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
//dosomething
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
//dosomething
            }

            override fun afterTextChanged(s: Editable) {
                if (musicFiles.isNotEmpty()) {
                    if (mStartText?.hasFocus() == true) {
                        try {
                            mStartPos = mPVMWSWaveformView.secondsToPixels(
                                mStartText?.getText()
                                    .toString().toDouble()
                            )
                            updateDisplay()
                        } catch (e: NumberFormatException) {
                            //dosomething
                        }
                    }
                    if (mEndText!!.hasFocus()) {
                        try {
                            mEndPos = mPVMWSWaveformView.secondsToPixels(
                                mEndText!!.getText()
                                    .toString().toDouble()
                            )
                            updateDisplay()
                        } catch (e2: NumberFormatException) {
                            //dosomething
                        }
                    }
                }
            }
        })

        mEndText!!.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
//dosomething
            }

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
//dosomething
            }

            override fun afterTextChanged(s: Editable) {
                if (musicFiles.isNotEmpty()) {
                    if (mStartText!!.hasFocus()) {
                        try {
                            mStartPos = mPVMWSWaveformView.secondsToPixels(
                                mStartText!!.getText()
                                    .toString().toDouble()
                            )
                            updateDisplay()
                        } catch (e: NumberFormatException) {
                            //dosomething
                        }
                    }
                    if (mEndText!!.hasFocus()) {
                        try {
                            mEndPos = mPVMWSWaveformView.secondsToPixels(
                                mEndText!!.getText()
                                    .toString().toDouble()
                            )
                            updateDisplay()
                        } catch (e2: NumberFormatException) {
                            //dosomething
                        }
                    }
                }
            }
        })

        mPlayButton!!.setOnClickListener(View.OnClickListener { v: View? -> onPlay(mStartPos) })

        mRewindButton!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (mIsPlaying) {
                var newPos = mPlayer!!.currentPosition + -10000
                if (mPVMWSWaveformView.pixelsToMillisecs(mStartPos) > newPos) {
                    mPlayStartMsec = mPVMWSWaveformView.pixelsToMillisecs(mStartPos)
                    Log.d(
                        "control_tag",
                        "loadGui: start: $mStartPos new: $newPos play:$mPlayStartMsec"
                    )
                }
                if (newPos < mPlayStartMsec) {
                    newPos = mPlayStartMsec
                }
                mPlayer!!.seekTo(newPos)
                return@OnClickListener
            }
            mStartMarker!!.requestFocus()
            markerFocus(mStartMarker!!)
        })

        mFfwdButton!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (mIsPlaying) {
                var newPos = mPlayer!!.currentPosition + 10000
                if (mPVMWSWaveformView.pixelsToMillisecs(mEndPos) >= newPos) {
                    mPlayEndMsec = mPVMWSWaveformView.pixelsToMillisecs(mEndPos)
                    Log.d("control_tag", "loadGui: end: $mEndPos new: $newPos play:$mPlayEndMsec")
                }
                if (newPos > mPlayEndMsec) {
                    newPos = mPlayEndMsec
                }
                mPlayer!!.seekTo(newPos)
                return@OnClickListener
            }
            mEndMarker!!.requestFocus()
            markerFocus(mEndMarker!!)
        })
        enableDisableButtons()

        mPVMWSWaveformView.setListener(this)
        mMaxPos = 0
        mLastDisplayedStartPos = -1
        mLastDisplayedEndPos = -1
        if (mSoundFile != null) {
            mPVMWSWaveformView.setSoundFile(mSoundFile)
//            mPVMWSWaveformView.setb(mSoundFile)
//            mSoundFile?.samplesPerFrame

            mPVMWSWaveformView.recomputeHeights(mDensity)
            mMaxPos = mPVMWSWaveformView.maxPos()
        }
//            mPVMWSWaveformView.zoomLevel = mWidth / mSoundFile!!.numFrames
//        val gt = mPVMWSWaveformView.
        mStartMarker!!.setListener(this)
        mStartMarker!!.setAlpha(255)
        mStartMarker!!.setFocusable(true)
        mStartMarker!!.setFocusableInTouchMode(true)
        mStartVisible = true

        mEndMarker!!.setListener(this)
        mEndMarker!!.setAlpha(255)
        mEndMarker!!.setFocusable(true)
        mEndMarker!!.setFocusableInTouchMode(true)
        mEndVisible = true
        updateDisplay()

        backimgMusic!!.setOnClickListener(View.OnClickListener { v: View? -> onBackPressed() })

        doneMusic!!.setOnClickListener(View.OnClickListener { v: View? ->
            if (flagsong) {
                onSave()
                val settings = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                val editor = settings.edit()
                editor.putString("musiccustom", selectedpvmwsMusicData!!.trackdata)
                editor.apply()
                MyApplication.getInstance().musicData = selectedpvmwsMusicData
            }
        })

        zoomIn?.setOnClickListener {
            if (mPVMWSWaveformView.canZoomIn()) {
                mPVMWSWaveformView.zoomIn()
            }
        }
        zoomOut?.setOnClickListener {
            if (mPVMWSWaveformView.canZoomOut()) {
                mPVMWSWaveformView.zoomOut()
            }
        }
    }

    fun loadFromFile() {
        mFile = File(mFilename)
        mExtension = getExtensionFromFilename(mFilename)
        val metadataReader = SongMetadataReader(this, mFilename)
        mTitle = metadataReader.mTitle
        mArtist = metadataReader.mArtist
        var titleLabel = mTitle
        if (mArtist != null && mArtist!!.length > 0) {
            titleLabel =
                StringBuilder(titleLabel.toString()).append(" - ").append(mArtist).toString()
        }
        title = titleLabel
        mLoadingLastUpdateTime = System.currentTimeMillis()
        mLoadingKeepGoing = true
        loaderLay!!.visibility = View.VISIBLE
        val listener = SoundFile.ProgressListener { fractionComplete: Double ->
            val now = System.currentTimeMillis()
            if (now - mLoadingLastUpdateTime > 100) {
                mLoadingLastUpdateTime = now
            }
            mLoadingKeepGoing
        }
        mCanSeekAccurately = false
        object : Thread() {
            override fun run() {
                mCanSeekAccurately = SeekTest.canSeekAccurately(getPreferences(0))

                try {
                    val player = MediaPlayer()
                    player.setDataSource(mFile!!.absolutePath)

                    player.prepare()
                    mPlayer = player
                } catch (e: IOException) {
                    mHandler!!.post {
                        handleFatalError(
                            "ReadError",
                            getResources().getText(R.string.read_error),
                            e
                        )
                    }
                }
            }
        }.start()
        object : Thread() {
            inner class Runn() : Runnable {
                override fun run() {
                    finishOpeningSoundFile()
                }
            }

            override fun run() {
                try {
                    mSoundFile = SoundFile.create(mFile!!.absolutePath, listener)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
                if (mSoundFile == null) {
                    val err: String
                    loaderLay!!.visibility = View.GONE
                    flagsong = true
                    val components =
                        mFile!!.name.lowercase(Locale.getDefault()).split("\\.".toRegex())
                            .dropLastWhile { it.isEmpty() }
                            .toTypedArray()
                    if (components.size < 2) {
                        err = resources.getString(R.string.no_extension_error)
                    } else {
                        err = StringBuilder(
                            resources
                                .getString(R.string.bad_extension_error).toString()
                        )
                            .append(" ").append(components[components.size - 1]).toString()
                    }
                    val finalErr = err
                    mHandler!!.post {
                        handleFatalError(
                            "UnsupportedExtension",
                            finalErr,
                            Exception()
                        )
                    }
                    return
                }
                runOnUiThread { loaderLay!!.setVisibility(View.GONE) }

                flagsong = true
                if (mLoadingKeepGoing) {
                    mHandler!!.post(Runn())
                } else {
                    finish()
                }

                runOnUiThread(Runnable { // Stuff that updates the UI
                    loaderLay!!.visibility = View.GONE
                })


                flagsong = true


                //                    mHandler.post(() -> handleFatalError("ReadError", getResources().getText(R.string.read_error), e));
            }
        }.start()
    }

    fun finishOpeningSoundFile() {
        mPVMWSWaveformView!!.setSoundFile(mSoundFile)
        mPVMWSWaveformView!!.recomputeHeights(mDensity)
        mMaxPos = mPVMWSWaveformView!!.maxPos()
        mLastDisplayedStartPos = -1
        mLastDisplayedEndPos = -1
        mTouchDragging = false
//        mOffset = 0
//        mOffsetGoal = 0
        mFlingVelocity = 0
        resetPositions()
        if (mEndPos > mMaxPos) {
            mEndPos = mMaxPos
        }
        updateDisplay()
        if (isFromItemClick) {
            onPlay(mStartPos)
        }
    }

    @Synchronized
    fun updateDisplay() {
//        Log.d("rate_tag", "updateDisplay: width: $mWidth")

        if (mIsPlaying) {
            val now = mPlayer!!.currentPosition + mPlayStartOffset
            val frames = mPVMWSWaveformView!!.millisecsToPixels(now)
            mPVMWSWaveformView!!.setPlayback(frames)
//            setOffsetGoalNoUpdate(frames - (mWidth / 2))
            if (now >= mPlayEndMsec) {
                handlePause()
            }
        }
        if (!mTouchDragging) {
            var offsetDelta: Int
            if (mFlingVelocity != 0) {
                offsetDelta = mFlingVelocity / 30
                if (mFlingVelocity > 80) {
                    mFlingVelocity -= 80
                } else if (mFlingVelocity < -80) {
                    mFlingVelocity += 80
                } else {
                    mFlingVelocity = 0
                }
//                mOffset += offsetDelta
                if (mOffset + (mWidth / 2) > mMaxPos) {
//                    mOffset = mMaxPos - (mWidth / 2)
                    mFlingVelocity = 0
                }
                if (mOffset < 0) {
//                    mOffset = 0
                    mFlingVelocity = 0
                }
//                mOffsetGoal = mOffset
            } else {
                offsetDelta = mOffsetGoal - mOffset
                if (offsetDelta > 10) {
                    offsetDelta /= 10
                } else if (offsetDelta > 0) {
                    offsetDelta = 1
                } else if (offsetDelta < -10) {
                    offsetDelta /= 10
                } else if (offsetDelta < 0) {
                    offsetDelta = -1
                } else {
                    offsetDelta = 0
                }
//                mOffset += offsetDelta
            }
        }
        mPVMWSWaveformView!!.setParameters(mStartPos, mEndPos, mOffset)
        mPVMWSWaveformView!!.invalidate()
        mStartMarker!!.contentDescription = "Start Marker" + " " + formatTime(mStartPos)
        mEndMarker!!.contentDescription = "End Marker" + " " + formatTime(mEndPos)
        var startX = (mStartPos - mOffset) - mMarkerLeftInset
        if (mStartMarker!!.width + startX < 0) {
            if (mStartVisible) {
                mStartMarker!!.setAlpha(0)
                mStartVisible = false
            }
            startX = 0
        } else if (!mStartVisible) {
            mHandler!!.postDelayed({
                mStartVisible = true
                mStartMarker!!.setAlpha(255)
            }, 0)
        }
        var endX = ((mEndPos - mOffset) - mEndMarker!!.width) + mMarkerRightInset
        if (mEndMarker!!.width + endX < 0) {
            if (mEndVisible) {
                mEndMarker!!.setAlpha(0)
                mEndVisible = false
            }
            endX = 0
        } else if (!mEndVisible) {
            mHandler!!.postDelayed({
                mEndVisible = true
                mEndMarker!!.setAlpha(255)
            }, 0)
        }
        Log.d("offSet", "updateDisplay: Offset: $mOffset")
        Log.d("offSet", "updateDisplay: gloalOffset: $mOffsetGoal")
        Log.d("offSet", "updateDisplay: startOffset: $mPlayStartOffset")
        Log.d("offSet", "updateDisplay: markerOffset: $mMarkerTopOffset")
        Log.d("offSet", "updateDisplay: sX: $startX")
        Log.d("offSet", "updateDisplay: eX: $endX")
        Log.d("offSet", "updateDisplay: max: $mMaxPos")
        try {
            Log.d("offSet", "updateDisplay: maxSec: ${mPVMWSWaveformView.pixelsToSeconds(mMaxPos)}")
        } catch (e: Exception) {
            Log.e("offSet", "updateDisplay: error: $e")
        }
        mStartMarker!!.layoutParams = AbsoluteLayout.LayoutParams(-2, -2, startX, mMarkerTopOffset)
        mEndMarker!!.layoutParams = AbsoluteLayout.LayoutParams(
            -2,
            -2,
            endX,
            (mPVMWSWaveformView.measuredHeight - mEndMarker!!.height) - mMarkerBottomOffset
        )
    }

    private fun enableDisableButtons() {
        if (mIsPlaying) {
            mPlayButton!!.setImageResource(R.drawable.ic_pause_v)
            mPlayButton!!.contentDescription = "Stop"
            return
        }
        mPlayButton!!.setImageResource(R.drawable.play)
        mPlayButton!!.contentDescription = "Play"
    }

    fun resetPositions() {
        mStartPos = mPVMWSWaveformView.secondsToPixels(0.0)
        mEndPos = mPVMWSWaveformView.secondsToPixels(mMaxPos.toDouble())
    }

    fun trap(pos: Int): Int {
        if (pos < 0) {
            return 0
        }
        if (pos > mMaxPos) {
            return mMaxPos
        }
        return pos
    }

    fun setOffsetGoalStart() {
        setOffsetGoal(mStartPos - (mWidth / 2))
    }

    fun setOffsetGoalStartNoUpdate() {
        setOffsetGoalNoUpdate(mStartPos - (mWidth / 2))
    }

    fun setOffsetGoalEnd() {
        setOffsetGoal(mEndPos - (mWidth / 2))
    }

    fun setOffsetGoalEndNoUpdate() {
        setOffsetGoalNoUpdate(mEndPos - (mWidth / 2))
    }

    fun setOffsetGoal(offset: Int) {
        setOffsetGoalNoUpdate(offset)
        updateDisplay()
    }

    fun setOffsetGoalNoUpdate(offset: Int) {
        if (!mTouchDragging) {
//            mOffsetGoal = offset
            if (mOffsetGoal + (mWidth / 2) > mMaxPos) {
//                mOffsetGoal = mMaxPos - (mWidth / 2)
            }
            if (mOffsetGoal < 0) {
//                mOffsetGoal = 0
            }
        }
    }

    fun formatTime(pixels: Int): String {
        if (mPVMWSWaveformView == null || !mPVMWSWaveformView!!.isInitialized) {
            return ""
        }
        return formatDecimal(mPVMWSWaveformView!!.pixelsToSeconds(pixels))
    }

    fun formatDecimal(x: Double): String {
        var xWhole = x.toInt()
        var xFrac = ((100.0 * (x - (xWhole.toDouble()))) + 0.5).toInt()
        if (xFrac >= 100) {
            xWhole++
            xFrac -= 100
            if (xFrac < 10) {
                xFrac *= 10
            }
        }
        if (xFrac < 10) {
            return StringBuilder(xWhole.toString()).append(".0").append(xFrac).toString()
        }
        return StringBuilder(xWhole.toString()).append(".").append(xFrac).toString()
    }

    @Synchronized
    fun handlePause() {
        if (mPlayer != null && mPlayer!!.isPlaying) {
            mPlayer!!.pause()
        }
        mPVMWSWaveformView.setPlayback(-1)
        mIsPlaying = false
        enableDisableButtons()
    }

    //play pause song
    @Synchronized
    fun onPlay(startPosition: Int) {
        if (mIsPlaying) {
            handlePause()
        } else if (!(mPlayer == null || startPosition == -1)) {
            try {
                Log.d(
                    "end_tag",
                    "onPlay: sp: $startPosition start: $mStartPos max: $mMaxPos end: $mEndPos"
                )

                mPlayStartMsec = mPVMWSWaveformView.pixelsToMillisecs(startPosition)

                mPlayEndMsec = if (startPosition < mStartPos) {
                    Log.d("end_tag", "onPlay: if: $mStartPos")

                    mPVMWSWaveformView.pixelsToMillisecs(mStartPos)
                } else if (startPosition > mEndPos) {
                    Log.d("end_tag", "onPlay: else if: max: $mMaxPos end: $mEndPos")

                    mPVMWSWaveformView.pixelsToMillisecs(mMaxPos)
                } else {
                    mPVMWSWaveformView.pixelsToMillisecs(mEndPos)
                }
                Log.d("end_tag", "onPlay: start: $mPlayStartMsec")
                Log.d("end_tag", "onPlay: end: $mPlayEndMsec")
                mPlayStartOffset = 0
                val startFrame =
                    mPVMWSWaveformView.secondsToFrames((mPlayStartMsec.toDouble()) * 0.0001)
                val endFrame =
                    mPVMWSWaveformView.secondsToFrames((mPlayEndMsec.toDouble()) * 0.0001)
                val startByte = mSoundFile!!.seekableFrameOffset
                val endByte = mSoundFile!!.seekableFrameOffset
                if ((mCanSeekAccurately && startByte >= 0) && endByte >= 0) {
                    mPlayer!!.reset()
                    mPlayer!!.setDataSource(
                        FileInputStream(mFile!!.absolutePath).fd,
                        startByte.toLong(),
                        (endByte - startByte).toLong()
                    )
                    mPlayer!!.prepare()
                    mPlayStartOffset = mPlayStartMsec

                    mPlayer!!.reset()
                    mPlayer!!.setDataSource(mFile!!.absolutePath)
                    mPlayer!!.prepare()
                    mPlayStartOffset = 0
                }
                mPlayer!!.setOnCompletionListener { handlePause() }
                mIsPlaying = true
                if (mPlayStartOffset == 0) {
                    mPlayer!!.seekTo(mPlayStartMsec)
                }
                mPlayer!!.start()
                updateDisplay()
                enableDisableButtons()
            } catch (e2: Exception) {
                showFinalAlert(e2, R.string.play_error)
            }
        }
    }

    fun showFinalAlert(e: Exception?, message: CharSequence) {
        val title: CharSequence
        if (e != null) {
            Log.e("", "Error: $message")
            Log.e("", getStackTrace(e))
            title = resources.getText(R.string.alert_title_failure)
            setResult(0, Intent())
        } else {
            Log.i("Ringdroid", "Success: $message")
            title = "Success"
        }
        AlertDialog.Builder(this, 0)
            .setTitle(title).setMessage(message)
            .setPositiveButton(R.string.alert_ok_button) { dialog: DialogInterface?, whichButton: Int -> finish() }
            .setCancelable(false).show()
    }

    fun showFinalAlert(e: Exception?, messageResourceId: Int) {
        showFinalAlert(e, resources.getText(messageResourceId))
    }

    fun makeRingtoneFilename(title: CharSequence, extension: String?): String {
        FileUtils.TEMP_DIRECTORY_AUDIO.mkdirs()
        val tempFile = File(FileUtils.TEMP_DIRECTORY_AUDIO, title.toString() + extension)
        if (tempFile.exists()) {
            FileUtils.deleteFile(tempFile)
        }
        return tempFile.absolutePath
    }

    fun saveRingtone(title: CharSequence) {
        val outPath = makeRingtoneFilename(title, mExtension)
        if (outPath == null) {
            showFinalAlert(Exception(), R.string.no_unique_filename)
            return
        }
        val startTime = mPVMWSWaveformView.pixelsToSeconds(mStartPos)
        val endTime = mPVMWSWaveformView.pixelsToSeconds(mEndPos)
        mPVMWSWaveformView.resetSamplesPerFrame()
        val startFrame = mPVMWSWaveformView.secondsToFrames(startTime)
        val endFrame = mPVMWSWaveformView.secondsToFrames(endTime)
        val duration = ((endTime - startTime) + 0.5).toInt()
        Log.d("save_tag", "saveRingtone: startT: $startTime")
        Log.d("save_tag", "saveRingtone: endT: $endTime")
        Log.d("save_tag", "saveRingtone: startFrame: $startFrame")
        Log.d("save_tag", "saveRingtone: endFrame: $endFrame")
        Log.d("save_tag", "saveRingtone: duration: $duration")
        loaderLay!!.visibility = View.VISIBLE
        val charSequence = title
        object : Thread() {
            inner class ProgressListener11 : SoundFile.ProgressListener {
                override fun reportProgress(frac: Double): Boolean {
                    return true
                }
            }

            override fun run() {
                val outFile = File(outPath)
                Log.e("oooooo", "run: $outPath")
                try {
                    mSoundFile!!.writeFile(outFile, startFrame, endFrame - startFrame)
                    SoundFile.create(outPath, ProgressListener11())
                    val str = outPath
                    val i = duration
                    mHandler!!.post { afterSavingRingtone(charSequence, str, outFile, i) }
                } catch (e: Exception) {
                    val errorMessage: CharSequence
                    var e2: Exception? = e
                    //                    loaderLay.setVisibility(View.GONE);
                    if (e2!!.message == "No space left on device") {
                        errorMessage = resources.getText(R.string.no_space_error)
                        e2 = null
                    } else {
                        errorMessage = resources.getText(R.string.write_error)
                    }
                    val finalErrorMessage = errorMessage
                    val finalException = e2
                    mHandler!!.post {
                        handleFatalError(
                            "WriteError",
                            finalErrorMessage,
                            finalException
                        )
                    }
                }
            }
        }.start()
    }

    fun afterSavingRingtone(title: CharSequence, outPath: String?, outFile: File, duration: Int) {
        if (outFile.length() <= 512) {
            outFile.delete()
            AlertDialog.Builder(this).setTitle(R.string.alert_title_failure)
                .setMessage(R.string.too_small_error)
                .setPositiveButton(R.string.alert_ok_button, null).setCancelable(false).show()
            return
        }
        val fileSize = outFile.length()
        val artist = resources.getText(R.string.artist_name) as String
        val values = ContentValues()
        values.put("_data", outPath)
        values.put("title", title.toString())
        values.put("_size", fileSize)
        values.put("mime_type", "audio/mpeg")
        values.put("artist", artist)
        values.put("duration", duration)
        values.put("is_music", true)
        //        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//            collection = MediaStore.Audio.Media.getContentUri(outPath); // added in @api<=29 to get the primary external storage
//            Log.e("111", "afterSavingRingtone: " + "12");
//            // To specify a location instead of the default music directory in external
//            values.put(MediaStore.Audio.Media.RELATIVE_PATH, (Environment.DIRECTORY_MUSIC));
//        } else {
//            // Your Old code
//
//            Log.e("111", "afterSavingRingtone: " + "11");
//            collection = Media.getContentUriForPath(outPath);
//        }
//        Log.e("audio", "duaration is " + collection+"--"+values);
//        Uri itemUri = getContentResolver().insert(collection, values);
//        setResult(-1, new Intent().setData(getContentResolver().insert(collection, values)));
//        setResult(-1, new Intent().setData(getContentResolver().insert(Media.getContentUriForPath(outPath), values)));
        selectedpvmwsMusicData!!.trackdata = outPath

        selectedpvmwsMusicData!!.trackDuration = (duration * 1000).toLong()
        MyApplication.getInstance().musicData = selectedpvmwsMusicData
        loaderLay!!.visibility = View.GONE
        finish()
    }

    fun handleFatalError(
        errorInternalName: CharSequence?,
        errorString: CharSequence?,
        exception: Exception?
    ) {
        Log.i("Ringdroid", "handleFatalError")
    }

    fun onSave() {
        if (mIsPlaying) {
            handlePause()
        }
        saveRingtone("temp")
    }

    fun enableZoomButtons() {
        mZoomInButton!!.isEnabled = mPVMWSWaveformView.canZoomIn()
        mZoomOutButton!!.isEnabled = mPVMWSWaveformView.canZoomOut()
    }

    fun getStackTrace(e: Exception): String {
        val stream = ByteArrayOutputStream()
        e.printStackTrace(PrintWriter(stream, true))
        return stream.toString()
    }

    fun getExtensionFromFilename(filename: String): String {
        return filename.substring(filename.lastIndexOf(46.toChar()), filename.length)
    }

    override fun onBackPressed() {
        if (flagsong) {
            setResult(0)

            if (isPlaying) {
                mPlayer!!.stop()
                mPlayer!!.release()
            }
            flagsong = false
        } else {
            if (isPlaying) {
                mPlayer!!.stop()
                mPlayer!!.release()
            }
        }

        super.onBackPressed()
    }


    internal inner class Run1 : Runnable {
        override fun run() {
            if (!(mStartPos == mLastDisplayedStartPos || mStartText!!.hasFocus())) {
                mStartText!!.text = formatTime(mStartPos)
                mLastDisplayedStartPos = mStartPos
            }
            if (!(mEndPos == mLastDisplayedEndPos || mEndText!!.hasFocus())) {
                mEndText!!.text = formatTime(mEndPos)
                mLastDisplayedEndPos = mEndPos
            }
            mHandler!!.postDelayed(mTimerRunnable, 100)
        }
    }


    inner class LoadMusics : AsyncTask<Void?, Void?, Void?>() {
        override fun doInBackground(vararg params: Void?): Void? {
            if (musicFilesByFolder.isNotEmpty()) {
                musicFolderName = (musicFilesByFolder.keys).sorted()
                if (musicFolderName.isNotEmpty()) {
                    musicFilesByFolder[musicFolderName[0]]?.let { it ->
                        mpvmwsMusicData = it
                    }
                }
            }
            if (mpvmwsMusicData.isNotEmpty()) {
                selectedpvmwsMusicData = mpvmwsMusicData[0]
                mFilename = selectedpvmwsMusicData!!.getTrackdata()
            } else {
                mFilename = "record"
            }
            return null
        }

        override fun onPreExecute() {
            super.onPreExecute()

            loaderLay!!.visibility = View.VISIBLE
        }


        override fun onPostExecute(result: Void?) {
            super.onPostExecute(result)
            loaderLay!!.visibility = View.GONE
            Log.d("empty_tag", "onPostExecute: fileName:"+mFilename)
            if (mFilename != "record") {
                setUpMusicFolderListAdapter()
                setUpMusicListAdapter()

                loadFromFile()
            } else if (mpvmwsMusicData.isEmpty()) {
                emptyText!!.visibility = View.VISIBLE
                mStartMarker!!.visibility = View.GONE
                mEndMarker!!.visibility = View.GONE

                Toast.makeText(
                    applicationContext,
                    "No Music found in device\nPlease add music in sdCard", Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    inner class MusicAdapter(var pvmwsMusicData: List<MusicData>) :
        RecyclerView.Adapter<MusicAdapter.Holder>() {
        var booleanArray: SparseBooleanArray = SparseBooleanArray()
        var mButton: RadioButton? = null
        var mSelectedChoice: Int = 0
        private var selectedPosition = -1

        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            var musicName: TextView = v.findViewById<View>(R.id.musicName) as TextView
            var radioButton: RadioButton = v.findViewById(R.id.radioButton)
        }

        init {
            booleanArray.put(0, true)
        }

        override fun onCreateViewHolder(parent: ViewGroup, paramInt: Int): Holder {
            return Holder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.pvmws_music_list_items, parent, false)
            )
        }

        override fun onBindViewHolder(holder: Holder, @SuppressLint("RecyclerView") pos: Int) {
            holder.musicName.text = pvmwsMusicData[pos].trackDisplayName
            holder.radioButton.isChecked = if (selectedPosition == -1) {
                selectedPosition = pos
                true
            } else {
                pos == selectedPosition
            }

            if (holder.radioButton.isChecked) {
                holder.radioButton.buttonTintList =
                    ColorStateList.valueOf(getColor(R.color.buttonColor))
            } else {
                holder.radioButton.buttonTintList = ColorStateList.valueOf(getColor(R.color.gray))
            }

            holder.itemView.setOnClickListener {
                setUpClick(pos)
            }
            holder.radioButton.setOnClickListener {
                setUpClick(pos)
            }
        }

        override fun getItemCount(): Int {
            return pvmwsMusicData.size
        }

        private fun setUpClick(pos: Int) {
            if (selectedPosition != pos) {
                selectedPosition = pos

                booleanArray.clear()
                if (mPlayer != null && mPlayer!!.isPlaying) {
                    mPlayer!!.reset()
                }
                Log.e("lllll", "onBindViewHolder: " + booleanArray.size())


                booleanArray.put(pos, true)
                Log.d("end_tag", "onPlay: sp: start: $mStartPos max: $mMaxPos end: $mEndPos")

                isFromItemClick = true
                mClickedFlag = true
                onPlay(-1)
                playMusic(pos)
                notifyDataSetChanged()
            } else {
                //toast msg
            }
        }

        private fun playMusic(pos: Int) {
            if (mSelectedChoice != pos) {
                selectedpvmwsMusicData = pvmwsMusicData[pos]
                mFilename = selectedpvmwsMusicData!!.getTrackdata()
                loadFromFile()
            }
            mSelectedChoice = pos
        }
    }

    inner class MusicFolderAdapter(private var folderNames: List<String>) :
        RecyclerView.Adapter<MusicFolderAdapter.Holder>() {
        private var booleanArray: SparseBooleanArray = SparseBooleanArray()
        private var mSelectedChoice: Int = 0
        private var selectedPosition = -1
        private var selectedFolder: TextView? = null

        inner class Holder(v: View) : RecyclerView.ViewHolder(v) {
            var folderName: TextView = v.findViewById<View>(R.id.name_folder) as TextView
        }

        init {
            booleanArray.put(0, true)
        }

        override fun onCreateViewHolder(parent: ViewGroup, paramInt: Int): Holder {
            return Holder(
                LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_audio_folder, parent, false)
            )
        }

        override fun onBindViewHolder(holder: Holder, @SuppressLint("RecyclerView") pos: Int) {
            holder.folderName.text = folderNames[pos]
            Log.d("folder_tag", "onBindViewHolder: ${folderNames[pos]}")

            if (selectedFolder == null) {
                selectedFolder = holder.folderName
                holder.folderName.setBackgroundColor(
                    resources.getColor(
                        R.color.selected_folder_name_bg,
                        null
                    )
                )
            }

            holder.itemView.setOnClickListener {
                if (selectedPosition != pos) {
                    selectedPosition = holder.adapterPosition

                    selectedFolder?.setBackgroundColor(
                        resources.getColor(
                            R.color.unselected_folder_name_bg,
                            null
                        )
                    )
                    holder.folderName.setBackgroundColor(
                        resources.getColor(
                            R.color.selected_folder_name_bg,
                            null
                        )
                    )
                    selectedFolder = holder.folderName

                    loadMusicList(pos)
//                    notifyDataSetChanged()
                } else {
                    //toast msg
                }
            }
        }

        override fun getItemCount(): Int {
            return folderNames.size
        }

        private fun loadMusicList(pos: Int) {
            onPlay(-1)

            booleanArray.clear()
            if (mPlayer != null && mPlayer!!.isPlaying) {
                mPlayer!!.reset()
            }
            Log.e("lllll", "onBindViewHolder: " + booleanArray.size())

            booleanArray.put(pos, true)
            Log.d("end_tag", "onPlay: sp: start: $mStartPos max: $mMaxPos end: $mEndPos")

            isFromItemClick = true
            mClickedFlag = true
            if (mSelectedChoice != pos) {
                mpvmwsMusicData = musicFilesByFolder[musicFolderName[pos]]!!
                if (mpvmwsMusicData.isNotEmpty()) {
                    selectedpvmwsMusicData = mpvmwsMusicData[0]
                    mFilename = selectedpvmwsMusicData!!.getTrackdata()
                    loadFromFile()
                } else {
                    mFilename = "record"
                }
                setUpMusicListAdapter()
            }
            mSelectedChoice = pos
        }
    }

    override fun onResume() {
        super.onResume()
    }


    private fun loadBanner() {
        adView = AdView(this)
        adView!!.adUnitId = this.getString(R.string.banner_id)
        banner_container!!.removeAllViews()
        banner_container!!.addView(adView)

        val adSize = adSize
        adView!!.setAdSize(adSize)

        val adRequest = AdRequest.Builder().build()

        // Start loading the ad in the background.
        adView!!.loadAd(adRequest)
    }

    private val adSize: AdSize
        get() {
            // Determine the screen width (less decorations) to use for the ad width.
            val display = windowManager.defaultDisplay
            val outMetrics = DisplayMetrics()
            display.getMetrics(outMetrics)

            val density = outMetrics.density

            var adWidthPixels = banner_container!!.width.toFloat()

            if (adWidthPixels == 0f) {
                adWidthPixels = outMetrics.widthPixels.toFloat()
            }

            val adWidth = (adWidthPixels / density).toInt()
            return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this, adWidth)
        }

    companion object {
        private const val PREFS_NAME = "preferenceName"
        fun onAbout(activity: Activity?) {
            AlertDialog.Builder(activity).setTitle(R.string.about_title)
                .setMessage(R.string.about_text)
                .setPositiveButton(R.string.alert_ok_button, null).setCancelable(false).show()
        }
    }
}
