package com.example.whiteboard_android_client;

import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.whiteboard_android_client.Models.Current_Stroke;
import com.example.whiteboard_android_client.Services.PaintView;
import com.example.whiteboard_android_client.Services.Record;
import com.example.whiteboard_android_client.Services.RecordAdapter;
import com.jaredrummler.android.colorpicker.ColorPickerDialog;
import com.jaredrummler.android.colorpicker.ColorPickerDialogListener;
import com.jaredrummler.android.colorpicker.ColorShape;
import com.microsoft.signalr.HubConnection;
import com.microsoft.signalr.HubConnectionBuilder;

import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity implements ColorPickerDialogListener {


    ExecutorService executor;
    HubConnection hub;

    EditText editTextName, editTextMessage;
    Button button, cllearButton , change;
    ArrayList<Record> records;
    RecyclerView recyclerView;
    RecordAdapter recordAdapter;

    SeekBar changeWidthPaint;

    PaintView paintView;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("Create_TRY", "////////////////////////////////////////");
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
     //   setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_main);

        editTextMessage = findViewById(R.id.inputMessage);
        editTextName = findViewById(R.id.inputName);
        button = findViewById(R.id.buttonSend);
        cllearButton = findViewById(R.id.paintClear);
        change = findViewById(R.id.btnColor);
        records = new ArrayList<>();
        recyclerView = findViewById(R.id.chatHistory);
        recordAdapter = new RecordAdapter(MainActivity.this, records);
        recyclerView.setAdapter(recordAdapter);
        changeWidthPaint = findViewById(R.id.widthPaint);

        paintView = findViewById(R.id.paintView);

        findViewById(R.id.radio_paint).setOnClickListener((view)->onRadioButtonClicked(view));
        findViewById(R.id.radio_erase).setOnClickListener((view)->onRadioButtonClicked(view));


        executor = Executors.newSingleThreadExecutor();
        hub = HubConnectionBuilder
                .create("http://192.168.100.106:5260/chat")
                .build();


        paintView.setExecutor(executor);
        paintView.setHub(hub);

        executor.execute(() -> {
            try {
                Log.d("CONNECT_TRY", "////////////////////////////////////////");
                hub.start().blockingAwait();
                runOnUiThread(() -> {
                    Record record = new Record("Status", "Successfully connected");
                    records.add(record);
                    recordAdapter.notifyDataSetChanged();
                    hub.invoke("A_signal_that_a_new_client_has_connected");

                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                Record record = new Record("Status", e.toString());
                records.add(record);
                recordAdapter.notifyDataSetChanged();
                });
                e.printStackTrace();
            }
        });
        hub.on("Receive_a_Message_to_Clients", (user, message) -> {
            runOnUiThread(() -> {
                Record record = new Record(user, message);
                records.add(record);
                recordAdapter.notifyDataSetChanged();
            });
        }, String.class, String.class);

        hub.on("Receive_a_Message_that_a_new_client_has_connected", (user) -> {
            runOnUiThread(() -> {
                Record record = new Record(user, " was connected");
                records.add(record);
                recordAdapter.notifyDataSetChanged();
            });
        }, String.class);

        hub.on("Receive_a_Stroke_to_Clients", (currentStroke_) -> {
            runOnUiThread(() -> {
                paintView.ReceiveStroke(currentStroke_);
            });

        }, Current_Stroke.class);

        hub.on("Receive_for_the_Android_client_that_the_line_has_ended",() -> {
            runOnUiThread(() -> {
                paintView.setFlagForCreateNewStroke();
            });

        });

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editTextName.getText().toString();
                String message = editTextMessage.getText().toString();
                if (!name.isEmpty() && !message.isEmpty()) {
                    executor.execute(() -> {
                        try {
                            hub.invoke("Sending_a_Message_to_Clients", name, message);
                            editTextMessage.setText("");
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }
            }
        });

        changeWidthPaint.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                paintView.changeStrokeWidth(changeWidthPaint.getProgress());
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });

        cllearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                paintView.clearCanvas();
            }
        });

        change.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
               // paintView.changeColor(change);
                createColorPickerDialog(1);
            }
        });



    }

    private void createColorPickerDialog(int id) {
        ColorPickerDialog.newBuilder()
                .setColor(Color.RED)
                .setDialogType(ColorPickerDialog.TYPE_PRESETS)
                .setAllowCustom(true)
                .setAllowPresets(true)
                .setColorShape(ColorShape.SQUARE)
                .setDialogId(id)
                .show(this);
    }

    @Override
    public void onColorSelected(int dialogId, int color) {
        if(dialogId == 1){
            paintView.changeColor(change , color);
        }
    }

    @Override
    public void onDialogDismissed(int dialogId) {
        Toast.makeText(this, "Dialog dismissed", Toast.LENGTH_SHORT).show();
    }

    public void onRadioButtonClicked(View view) {
        RadioButton radio = (RadioButton) view;
        boolean checked = radio.isChecked();
        String text = radio.getText().toString();
        switch(text) {
            case "paint":
                if(checked)paintView.setPaint(true);
                break;
            case "erase":
                if(checked)paintView.setPaint(false);
                break;
        }
    }
}