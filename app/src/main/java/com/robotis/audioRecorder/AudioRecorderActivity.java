package com.robotis.audioRecorder;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.media.PlaybackParams;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.NonNull;
import com.google.android.material.snackbar.Snackbar;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.afollestad.materialdialogs.DialogAction;
import com.afollestad.materialdialogs.MaterialDialog;
import com.github.javiersantos.materialstyleddialogs.MaterialStyledDialog;
import com.github.javiersantos.materialstyleddialogs.enums.Style;
import com.robotis.audioRecorder.model.AudioChannel;
import com.robotis.audioRecorder.model.AudioSampleRate;
import com.robotis.audioRecorder.model.AudioSource;
import com.robotis.sdk.connection.ApplicationROBOTIS;
import com.robotis.smart.R;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

/* OJW5014_20250901
//import omrecorder.AudioChunk;
//import omrecorder.OmRecorder;
//import omrecorder.PullTransport;
//import omrecorder.Recorder;
//
//public class AudioRecorderActivity extends AppCompatActivity
//        implements PullTransport.OnAudioChunkPulledListener, MediaPlayer.OnCompletionListener {
*/
public class AudioRecorderActivity extends AppCompatActivity
        implements MediaPlayer.OnCompletionListener {

    private String filePathTemp;
    private String filePathOriginal;
    private AudioSource source;
    private AudioChannel channel;
    private AudioSampleRate sampleRate;
    private int color;
    private boolean autoStart;
    private boolean keepDisplayOn;
    private boolean previewUi;

    private MediaPlayer player;
    private MediaRecorder recorder; // OJW5014_20250901
//    private VisualizerHandler visualizerHandler;

    private Handler amplitudeHandler; // OJW5014_20250901
    private Runnable amplitudeRunnable; // OJW5014_20250901

    private Timer timer;
//    private MenuItem saveMenuItem;
    private int recorderSecondsElapsed;
    private int playerSecondsElapsed;
    private boolean isRecording;
    private boolean isPaused; // OJW5014_20250901

    private RelativeLayout contentLayout;
//    private GLAudioVisualizationView visualizerView;
    private TextView statusView;
    private TextView timerView;
    private ImageButton restartView;
    private ImageButton recordView;
    private ImageButton playView;

    private SeekBar seekBarPitch;
    private SeekBar seekBarSpeed;
    private TextView pitchValue;
    private TextView speedValue;

    public static final String VOICE_FILE_TEMP = ".temp.wav";
    public static final String VOICE_FILE_DRR = ".custom.wav";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.aar_activity_audio_recorder);

        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        ActionBar actionBar = getSupportActionBar();
        actionBar.setDisplayHomeAsUpEnabled(true);

        if(savedInstanceState != null) {
            filePathOriginal = savedInstanceState.getString(AndroidAudioRecorder.EXTRA_FILE_PATH);
            source = (AudioSource) savedInstanceState.getSerializable(AndroidAudioRecorder.EXTRA_SOURCE);
            channel = (AudioChannel) savedInstanceState.getSerializable(AndroidAudioRecorder.EXTRA_CHANNEL);
            sampleRate = (AudioSampleRate) savedInstanceState.getSerializable(AndroidAudioRecorder.EXTRA_SAMPLE_RATE);
            color = savedInstanceState.getInt(AndroidAudioRecorder.EXTRA_COLOR);
            autoStart = savedInstanceState.getBoolean(AndroidAudioRecorder.EXTRA_AUTO_START);
            keepDisplayOn = savedInstanceState.getBoolean(AndroidAudioRecorder.EXTRA_KEEP_DISPLAY_ON);
            previewUi = savedInstanceState.getBoolean(AndroidAudioRecorder.EXTRA_PREVIEW_UI);
        } else {
            filePathOriginal = getIntent().getStringExtra(AndroidAudioRecorder.EXTRA_FILE_PATH);
            source = (AudioSource) getIntent().getSerializableExtra(AndroidAudioRecorder.EXTRA_SOURCE);
            channel = (AudioChannel) getIntent().getSerializableExtra(AndroidAudioRecorder.EXTRA_CHANNEL);
            sampleRate = (AudioSampleRate) getIntent().getSerializableExtra(AndroidAudioRecorder.EXTRA_SAMPLE_RATE);
            color = getIntent().getIntExtra(AndroidAudioRecorder.EXTRA_COLOR, Color.BLACK);
            autoStart = getIntent().getBooleanExtra(AndroidAudioRecorder.EXTRA_AUTO_START, false);
            keepDisplayOn = getIntent().getBooleanExtra(AndroidAudioRecorder.EXTRA_KEEP_DISPLAY_ON, false);
            previewUi = getIntent().getBooleanExtra(AndroidAudioRecorder.EXTRA_PREVIEW_UI, false);
        }

        if(keepDisplayOn){
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }

//        if (getSupportActionBar() != null) {
//            getSupportActionBar().setHomeButtonEnabled(true);
//            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
//            getSupportActionBar().setDisplayShowTitleEnabled(false);
//            getSupportActionBar().setElevation(0);
//            getSupportActionBar().setBackgroundDrawable(
//                    new ColorDrawable(Util.getDarkerColor(color)));
//            getSupportActionBar().setHomeAsUpIndicator(
//                    ContextCompat.getDrawable(this, R.drawable.aar_ic_clear));
//        }

//        visualizerView = new GLAudioVisualizationView.Builder(this)
//                .setLayersCount(1)
//                .setWavesCount(6)
//                .setWavesHeight(R.dimen.aar_wave_height)
//                .setWavesFooterHeight(R.dimen.aar_footer_height)
//                .setBubblesPerLayer(20)
//                .setBubblesSize(R.dimen.aar_bubble_size)
//                .setBubblesRandomizeSize(true)
//                .setBackgroundColor(Util.getDarkerColor(color))
//                .setLayerColors(new int[]{color})
//                .build();
//        visualizerView.setVisibility(View.INVISIBLE);

        contentLayout = (RelativeLayout) findViewById(R.id.content);
        statusView = (TextView) findViewById(R.id.status);
        timerView = (TextView) findViewById(R.id.timer);
        restartView = (ImageButton) findViewById(R.id.restart);
        recordView = (ImageButton) findViewById(R.id.record);
        playView = (ImageButton) findViewById(R.id.play);

        seekBarPitch = (SeekBar) findViewById(R.id.seekBarPitch);
        seekBarSpeed = (SeekBar) findViewById(R.id.seekBarSpeed);
        seekBarPitch.setProgressDrawable(getResources().getDrawable(R.drawable.seekbar_progress));
        seekBarSpeed.setProgressDrawable(getResources().getDrawable(R.drawable.seekbar_progress));

        pitchValue = (TextView) findViewById(R.id.pitchValue);
        speedValue = (TextView) findViewById(R.id.speedValue);

        pitchValue.setText("Pitch " + getValueForDisplay(seekBarPitch.getProgress()));
        speedValue.setText("Speed " + getValueForDisplay(seekBarSpeed.getProgress()));

        seekBarPitch.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                pitchValue.setText("Pitch " + getValueForDisplay(i));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        seekBarSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
                speedValue.setText("Speed " + getValueForDisplay(i));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        contentLayout.setBackgroundColor(Util.getDarkerColor(color));
//        contentLayout.addView(visualizerView, 0);
        restartView.setVisibility(View.INVISIBLE);
        playView.setVisibility(View.INVISIBLE);

        if(Util.isBrightColor(color)) {
            ContextCompat.getDrawable(this, R.drawable.aar_ic_clear)
                    .setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_ATOP);
            ContextCompat.getDrawable(this, R.drawable.aar_ic_check)
                    .setColorFilter(Color.BLACK, PorterDuff.Mode.SRC_ATOP);
            statusView.setTextColor(Color.BLACK);
            timerView.setTextColor(Color.BLACK);
            restartView.setColorFilter(Color.BLACK);
            recordView.setColorFilter(Color.BLACK);
            playView.setColorFilter(Color.BLACK);
        }

        filePathTemp = ((ApplicationROBOTIS) getApplicationContext()).AUDIO_DIR + File.separator + VOICE_FILE_TEMP;

        if (new File(filePathOriginal).exists()) {
            pauseRecording();
            copyFile(filePathOriginal, filePathTemp);
        }

        if (previewUi) {
            setTitle(R.string.preview);

            ((RelativeLayout) findViewById(R.id.previewLayout)).setVisibility(View.VISIBLE);
            ((TextView) findViewById(R.id.drr_voice_desc)).setVisibility(View.INVISIBLE);

            restartView.setVisibility(View.INVISIBLE);
            recordView.setVisibility(View.INVISIBLE);
        }

        if (filePathOriginal.indexOf(VOICE_FILE_DRR) < 0) {
            ((TextView) findViewById(R.id.drr_voice_desc)).setVisibility(View.INVISIBLE);
        }


        /////////////////////////////////////////////////////////////
        // OJW5014_20250901 - 추가
        /////////////////////////////////////////////////////////////
        // Initialize amplitude handler
        amplitudeHandler = new Handler();
        amplitudeRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRecording && recorder != null) {
                    try {
                        int amplitude = recorder.getMaxAmplitude();
                        onAmplitudeReceived(amplitude);
                        amplitudeHandler.postDelayed(this, 100); // Update every 100ms
                    } catch (Exception e) {
                        Log.e("AudioRecorder", "Error getting amplitude: " + e.getMessage());
                    }
                }
            }
        };
        /////////////////////////////////////////////////////////////
        /////////////////////////////////////////////////////////////

    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
    }

    @Override
    public void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        if(autoStart && !isRecording){
            toggleRecording(null);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
//        try {
//            visualizerView.onResume();
//        } catch (Exception e){ }
    }

    @Override
    protected void onPause() {
        restartRecording(null);
//        try {
//            visualizerView.onPause();
//        } catch (Exception e){ }
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        if (!previewUi) {
            MaterialStyledDialog dialog = new MaterialStyledDialog.Builder(AudioRecorderActivity.this)
                    .setTitle(R.string.exit_smart_activity_title)
                    .setDescription(getString(R.string.do_you_want_save_it) + "\n" + getString(R.string.drr_voice_description))
                    .setStyle(Style.HEADER_WITH_TITLE)
                    .setCancelable(true)
                    .setNegativeText(R.string.msg_exit)
                    .setPositiveText(R.string.msg_save)
                    .onPositive(new MaterialDialog.SingleButtonCallback() {
                        @Override
                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                            selectAudio();
                            if ("00:00:00".equalsIgnoreCase(timerView.getText().toString())) {
                                showSnackbar("Initialized Successfully");
                            } else {
                                showSnackbar("Saved Successfully");
                            }

                            new Handler().postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    finish();
                                }
                            }, 2000);
                        }
                    })
                    .onNegative(new MaterialDialog.SingleButtonCallback() {
                        @Override
                        public void onClick(@NonNull MaterialDialog dialog, @NonNull DialogAction which) {
                            finish();
                        }
                    })
                    .show();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        restartRecording(null);
//        setResult(RESULT_CANCELED);
//        try {
//            visualizerView.release();
//        } catch (Exception e){ }

        if (filePathTemp != null) {
            new File(filePathTemp).delete();
        }

        if (recorder != null) {
            // TODO 레코더를 널해야 할 듯.

            releaseRecorder(); // OJW5014_20250901
        }


        /////////////////////////////////////////////////////////////
        // OJW5014_20250901 - 추가
        /////////////////////////////////////////////////////////////
        if (amplitudeHandler != null) {
            amplitudeHandler.removeCallbacks(amplitudeRunnable);
        }
        /////////////////////////////////////////////////////////////
        /////////////////////////////////////////////////////////////

        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(AndroidAudioRecorder.EXTRA_FILE_PATH, filePathOriginal);
        outState.putInt(AndroidAudioRecorder.EXTRA_COLOR, color);
        super.onSaveInstanceState(outState);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.aar_audio_recorder, menu);
//        saveMenuItem = menu.findItem(R.id.action_save);
//
//        if (previewUi) {
//            saveMenuItem.setVisible(false);
//        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int i = item.getItemId();
        if (i == android.R.id.home) {
            onBackPressed();
            return true;
//        } else if (i == R.id.action_save) {
//            selectAudio();
//            if ("00:00:00".equalsIgnoreCase(timerView.getText().toString())) {
//                showSnackbar("Initialized Successfully");
//            } else {
//                showSnackbar("Saved Successfully");
//            }
        }
        return super.onOptionsItemSelected(item);
    }



    /////////////////////////////////////////////////////////////
    // OJW5014_20250901 - 추가
    /////////////////////////////////////////////////////////////
    private void onAmplitudeReceived(int amplitude) {
        // This replaces the onAudioChunkPulled method
        float normalizedAmplitude = isRecording ? (float) amplitude / 32768.0f : 0f;
        // You can use this amplitude for visualization or other purposes
        // For example: animateVoice(normalizedAmplitude);
    }
    /////////////////////////////////////////////////////////////
        // OJW5014_20250901 - 삭제
    /////////////////////////////////////////////////////////////
    /*
    @Override
    public void onAudioChunkPulled(AudioChunk audioChunk) {
        float amplitude = isRecording ? (float) audioChunk.maxAmplitude() : 0f;
//        visualizerHandler.onDataReceived(amplitude);
    }
     */
    /////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////

    @Override
    public void onCompletion(MediaPlayer mediaPlayer) {
        stopPlaying();
    }

    private void selectAudio() {
        stopRecording(true);
//        setResult(RESULT_OK);
    }

    public void toggleRecording(View v) {
        stopPlaying();
        Util.wait(100, new Runnable() {
            @Override
            public void run() {
                if (isRecording) {
                    pauseRecording();
                } else {
                    restartRecording(null);
                    resumeRecording();
                }
            }
        });
    }

    public void togglePlaying(View v){
        pauseRecording();
        Util.wait(100, new Runnable() {
            @Override
            public void run() {
                if(isPlaying()){
                    stopPlaying();
                } else {
                    startPlaying();
                }
            }
        });
    }

    public void restartRecording(View v){
        if(isRecording) {
            stopRecording(false);
        } else if(isPlaying()) {
            stopPlaying();
        } else {
//            visualizerHandler = new VisualizerHandler();
//            visualizerView.linkTo(visualizerHandler);
//            visualizerView.release();
//            if(visualizerHandler != null) {
//                visualizerHandler.stop();
//            }
        }
//        if (saveMenuItem != null && !previewUi)
//            saveMenuItem.setVisible(true);
        statusView.setVisibility(View.INVISIBLE);
        restartView.setVisibility(View.INVISIBLE);
        playView.setVisibility(View.INVISIBLE);
        recordView.setImageResource(R.drawable.aar_ic_rec);
        timerView.setText("00:00:00");
        recorderSecondsElapsed = 0;
        playerSecondsElapsed = 0;
        isPaused = false;
    }

    private void resumeRecording() {
        isRecording = true;
//        if (saveMenuItem != null && !previewUi)
//            saveMenuItem.setVisible(false);
        statusView.setText(R.string.aar_recording);
        statusView.setVisibility(View.VISIBLE);
        restartView.setVisibility(View.INVISIBLE);
        playView.setVisibility(View.INVISIBLE);
        recordView.setImageResource(R.drawable.aar_ic_pause);
        playView.setImageResource(R.drawable.aar_ic_play);

//        visualizerHandler = new VisualizerHandler();
//        visualizerView.linkTo(visualizerHandler);

        if(recorder == null) {
            timerView.setText("00:00:00");
            //////////////////////////////////////
            setupRecorder(); // OJW5014_20250901 - 추가
            //////////////////////////////////////
            // OJW5014_20250901 - 삭제
//            try {
//                recorder = OmRecorder.wav(
//                        new PullTransport.Default(Util.getMic(source, channel, sampleRate), AudioRecorderActivity.this),
//                        new File(filePathTemp));
//            } catch (Exception e) {
//                Toast.makeText(getApplicationContext(), "1xx " + filePathTemp, Toast.LENGTH_LONG).show();
//            }
            //////////////////////////////////////
        }

        //////////////////////////////////////
        // OJW5014_20250901 - 추가
        try {
            if (isPaused && Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                recorder.resume();
            } else {
                recorder.start();
            }

            // Start amplitude monitoring
            Handler amplitudeHandler = null;
            amplitudeHandler.post(amplitudeRunnable);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Recording failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
        //////////////////////////////////////
        // OJW5014_20250901 - 삭제        
//        try {
//            recorder.resumeRecording();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        //////////////////////////////////////
        Log.i("ROBOTIS", "### resumeRecording : " + filePathTemp);

        startTimer();
    }

    /////////////////////////////////////////////////////////////
    // OJW5014_20250901 - 추가
    /////////////////////////////////////////////////////////////
    private void releaseRecorder() {
        if (recorder != null) {
            try {
                recorder.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
            recorder = null;
        }
    }

    private void setupRecorder() {
        try {
            recorder = new MediaRecorder();

            // Set audio source based on the source parameter
            int audioSource = getMediaRecorderAudioSource(source);
            recorder.setAudioSource(audioSource);

            // Set output format - using 3GP for compatibility
            recorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);

            // Set audio encoder
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);

            // Set audio sampling rate if supported
            if (sampleRate != null) {
                recorder.setAudioSamplingRate(getSampleRateValue(sampleRate));
            }

            // Set audio channels if supported
            if (channel != null) {
                recorder.setAudioChannels(getChannelValue(channel));
            }

            recorder.setOutputFile(filePathTemp);
            recorder.prepare();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Setup failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private int getMediaRecorderAudioSource(AudioSource source) {
        if (source == null) return MediaRecorder.AudioSource.MIC;

        // You'll need to map your AudioSource enum to MediaRecorder constants
        // This is a basic mapping - adjust according to your AudioSource enum
        switch (source.toString()) {
            case "MIC":
                return MediaRecorder.AudioSource.MIC;
            case "VOICE_RECOGNITION":
                return MediaRecorder.AudioSource.VOICE_RECOGNITION;
            case "CAMCORDER":
                return MediaRecorder.AudioSource.CAMCORDER;
            default:
                return MediaRecorder.AudioSource.MIC;
        }
    }

    private int getSampleRateValue(AudioSampleRate sampleRate) {
        if (sampleRate == null) return 44100;

        // Map your AudioSampleRate enum to actual values
        // This is a basic mapping - adjust according to your enum
        switch (sampleRate.toString()) {
            case "SAMPLE_RATE_8000":
                return 8000;
            case "SAMPLE_RATE_16000":
                return 16000;
            case "SAMPLE_RATE_22050":
                return 22050;
            case "SAMPLE_RATE_44100":
                return 44100;
            default:
                return 44100;
        }
    }

    private int getChannelValue(AudioChannel channel) {
        if (channel == null) return 1;

        // Map your AudioChannel enum to actual values
        switch (channel.toString()) {
            case "MONO":
                return 1;
            case "STEREO":
                return 2;
            default:
                return 1;
        }
    }
    /////////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////////
    private void pauseRecording() {
        isRecording = false;
        isPaused = true; // OJW5014_20250901
//        if(!isFinishing()) {
//            if (saveMenuItem != null && !previewUi)
//                saveMenuItem.setVisible(true);
//        }
        statusView.setText(R.string.aar_paused);
        statusView.setVisibility(View.VISIBLE);
        if (!previewUi) {
            restartView.setVisibility(View.VISIBLE);
        }
        playView.setVisibility(View.VISIBLE);
        recordView.setImageResource(R.drawable.aar_ic_rec);
        playView.setImageResource(R.drawable.aar_ic_play);

//        visualizerView.release();
//        if(visualizerHandler != null) {
//            visualizerHandler.stop();
//        }

        /////////////////////////////////////////////////
        // OJW5014_20250901 - 추가
        /////////////////////////////////////////////////
        if (recorder != null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    recorder.pause();
                } else {
                    // For older versions, we need to stop and recreate
                    recorder.stop();
                    recorder.reset();
                    recorder.release();
                    recorder = null;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Stop amplitude monitoring
        amplitudeHandler.removeCallbacks(amplitudeRunnable);
        /////////////////////////////////////////////////
        /* // OJW5014_20250901 - 삭제
        if (recorder != null) {
            recorder.pauseRecording();
        }
        */
        /////////////////////////////////////////////////
        /////////////////////////////////////////////////

        stopTimer();
    }

    private void stopRecording(boolean doSave){
        Log.i("ROBOTIS", "### stopRecording(boolean doSave)");
//        visualizerView.release();
//        if(visualizerHandler != null) {
//            visualizerHandler.stop();
//        }

        recorderSecondsElapsed = 0;

        /////////////////////////////////////////////////
        // OJW5014_20250901 - 추가
        /////////////////////////////////////////////////
        isRecording = false;
        isPaused = false;

        if (recorder != null) {
            try {
                recorder.stop();
                recorder.reset();
                Log.i("ROBOTIS", "### recorder.stop();");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                releaseRecorder();
            }
        }

        // Stop amplitude monitoring
        amplitudeHandler.removeCallbacks(amplitudeRunnable);

        if (doSave) {
            copyFile(filePathTemp, filePathOriginal);
            if ("00:00:00".equalsIgnoreCase(timerView.getText().toString())) {
                if (filePathOriginal != null) {
                    new File(filePathOriginal).delete();
                }

                if (filePathTemp != null) {
                    new File(filePathTemp).delete();
                }
                setResult(RESULT_CANCELED);
            } else {
                Bundle extras = new Bundle();
                extras.putString("path", filePathOriginal);
                setResult(RESULT_OK, new Intent().putExtras(extras));
            }
        }
        /////////////////////////////////////////////////
        // OJW5014_20250901 - 삭제
        /*
        isRecording = false;
        isPaused = false; // OJW5014_20250901

        if (recorder != null) {
            recorder.stopRecording();
            Log.i("ROBOTIS", "### recorder.stopRecording();");
            recorder = null;
        }

        if (doSave) {
            copyFile(filePathTemp, filePathOriginal);
            if ("00:00:00".equalsIgnoreCase(timerView.getText().toString())) {
                if (filePathOriginal != null) {
                    new File(filePathOriginal).delete();
                }

                if (filePathTemp != null) {
                    new File(filePathTemp).delete();
                }
                setResult(RESULT_CANCELED);
            } else {
                Bundle extras = new Bundle();
                extras.putString("path", filePathOriginal);
                setResult(RESULT_OK, new Intent().putExtras(extras));
            }

//            finish();
        }
         */
        /////////////////////////////////////////////////
        /////////////////////////////////////////////////

        stopTimer();
    }

    private void copyFile (final String src, final String des) {
        Log.i("ROBOTIS", "### copyFile START");
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            statusView.setText(R.string.aar_preparing);
                            playView.setVisibility(View.INVISIBLE);
                        }
                    });

                    FileInputStream fis = new FileInputStream(src);
                    FileOutputStream fos = new FileOutputStream(des);
                    byte[] buf = new byte[1024];
                    int len;

                    while ((len = fis.read(buf)) > 0) {
                        fos.write(buf, 0, len);
                    }
                    fis.close();
                    fos.close();
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        statusView.setText("");
                        playView.setVisibility(View.VISIBLE);
                    }
                });

                Log.i("ROBOTIS", "### copyFile : " + des);
            }
        }).start();
    }

    private void startPlaying(){
        try {
            stopRecording(false);
            Log.i("ROBOTIS", "### startPlaying : " + filePathTemp);
            if (new File(filePathTemp).exists() && !statusView.getText().toString().equalsIgnoreCase(getString(R.string.aar_preparing))) {
                player = new MediaPlayer();
                player.setDataSource(filePathTemp);
                player.prepare();

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    PlaybackParams params = new PlaybackParams();
                    float pitch = getValueForDisplay(seekBarPitch.getProgress());
                    float speed = getValueForDisplay(seekBarSpeed.getProgress());

                    pitch = getValueForMediaplayer(pitch);
                    speed = getValueForMediaplayer(speed);

                    params.setPitch(pitch);
                    params.setSpeed(speed);
                    player.setPlaybackParams(params);
                    Log.i("ROBOTIS", "### pitch, speed : " + pitch + " / " + speed + " / " + seekBarPitch.getProgress() + " / " + seekBarSpeed.getProgress());
                }

                player.setOnCompletionListener(this); // OJW5014_20250901
                player.start();
            }

//            visualizerView.linkTo(DbmHandler.Factory.newVisualizerHandler(this, player));
//            visualizerView.post(new Runnable() {
//                @Override
//                public void run() {
//                    player.setOnCompletionListener(AudioRecorderActivity.this);
//                }
//            });

            timerView.setText("00:00:00");
            statusView.setText(R.string.aar_playing);
            statusView.setVisibility(View.VISIBLE);
            playView.setImageResource(R.drawable.aar_ic_stop);

            playerSecondsElapsed = 0;
            startTimer();
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    private void stopPlaying(){
        statusView.setText("");
        statusView.setVisibility(View.INVISIBLE);
        playView.setImageResource(R.drawable.aar_ic_play);

//        visualizerView.release();
//        if(visualizerHandler != null) {
//            visualizerHandler.stop();
//        }

        if(player != null){
            try {
                player.stop();
                player.reset();
                player.release();
                player = null;
            } catch (Exception e){
                e.printStackTrace();
            }
        }

        stopTimer();
    }

    private boolean isPlaying(){
        try {
            Log.i("ROBOTIS", "### isPlaying : " + player.isPlaying() + " / " + isRecording);
            return player != null && player.isPlaying() && !isRecording;
        } catch (Exception e){
            Log.i("ROBOTIS", "### isPlaying : " + e.toString());
            return false;
        }
    }

    private void startTimer(){
        stopTimer();
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                updateTimer();
            }
        }, 0, 1000);
    }

    private void stopTimer(){
        if (timer != null) {
            timer.cancel();
            timer.purge();
            timer = null;
        }
    }

    private void updateTimer() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if(isRecording) {
                    recorderSecondsElapsed++;
                    timerView.setText(Util.formatSeconds(recorderSecondsElapsed));
                } else if(isPlaying()){
                    playerSecondsElapsed++;
                    timerView.setText(Util.formatSeconds(playerSecondsElapsed));
                } else if(!isPlaying()){
                    Log.i("ROBOTIS", "### aar_ic_play !isPlaying()");
                    playView.setImageResource(R.drawable.aar_ic_play);
                    statusView.setText("");
                    if (timer != null) {
                        timer.cancel();
                    }
                }
            }
        });
    }

    protected void showSnackbar(@NonNull String message) {
        View view = findViewById(android.R.id.content);
        if (view != null) {
            Snackbar.make(view, message, Snackbar.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        }
    }

    private int getValueForDisplay(int value) {
        return value - 8;
    }

    public static float getValueForMediaplayer (float value) {
        if (value > 8) {
            value = value - 256;
        }

        float returnValue = 1.0f;
        if (value < 0) {
            returnValue = 1 + (value * 0.1f); // 1 ~ 0.2
        } else if (value > 0) {
            returnValue = 1 + (value * 0.1f); // 1 ~ 1.8
        } else {
            returnValue = 1;
        }
        return returnValue;
    }
}
