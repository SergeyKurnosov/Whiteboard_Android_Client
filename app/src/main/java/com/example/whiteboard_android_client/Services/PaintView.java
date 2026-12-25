package com.example.whiteboard_android_client.Services;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.whiteboard_android_client.Models.Current_Stroke;
import com.example.whiteboard_android_client.Models.Current_Point;
import com.microsoft.signalr.HubConnection;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;

public class PaintView extends View {

    Current_Stroke currentStrokeSend;

    boolean flagForCreateNewStroke = true;

    HubConnection hub;
    ExecutorService executor;
    boolean isPaint = true;

    ArrayList<Stroke> strokes = new ArrayList<>();
    Stroke cuttentStroke;
    int currentColor = Color.BLACK;
    float strokeWidth = 10f;

    public void setPaint(boolean paint) {
        isPaint = paint;
    }




    public PaintView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        currentStrokeSend = new Current_Stroke();


    }


    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int layer = canvas.saveLayer(0, 0, getWidth(), getHeight(), null);
        for (Stroke stroke : strokes) {
            canvas.drawPath(stroke.path, stroke.paint);
        }

        canvas.restoreToCount(layer);
    }


    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:

                if(!isPaint){
                    cuttentStroke = new Stroke(strokeWidth);
                    cuttentStroke.path.moveTo(x, y);
                    strokes.add(cuttentStroke);
                }
                else{

                    cuttentStroke = new Stroke(currentColor, strokeWidth);
                    cuttentStroke.path.moveTo(x, y);
                    strokes.add(cuttentStroke);

                    currentStrokeSend.points.add(new Current_Point((x) / getWidth(), (y) / getHeight()));

                }

                return true;

            case MotionEvent.ACTION_MOVE:
                if (cuttentStroke != null) {
                    cuttentStroke.path.lineTo(x, y);

                    if(isPaint){
                        currentStrokeSend.points.add(new Current_Point((x) / getWidth(), (y) / getHeight()));
                        SendStoke();
                        if (currentStrokeSend.points.size() > 2) {
                            currentStrokeSend.points.remove(0);
                        }
                    }

                }
                break;
            case MotionEvent.ACTION_UP:
                currentStrokeSend = new Current_Stroke();
                currentStrokeSend.color = String.format("#%06X", currentColor & 0xFFFFFF);
                currentStrokeSend.width = (int) strokeWidth;
                break;
        }
        invalidate();
        return true;
    }

    public void changeColor(Button button, int color) {
        currentColor = color;
        button.setBackgroundColor(currentColor);
        currentStrokeSend.color = String.format("#%06X", color & 0xFFFFFF);

    }

    public  void changeStrokeWidth(float newWidth){
        strokeWidth = newWidth;
        currentStrokeSend.width = (int) newWidth;
    }


    public void clearCanvas() {
        strokes.clear();
        invalidate();
    }


    public void SendStoke() {
        try {
            executor.execute(() -> {
                try {
                    Log.d("Param", String.valueOf(currentStrokeSend.points.size()));
                    hub.invoke("Sending_a_Stroke_to_Clients", currentStrokeSend);

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void ReceiveStroke(Current_Stroke currentStroke_) {
        if (currentStroke_.points.isEmpty())
            return;

        Current_Point first = null;
        first = currentStroke_.points.get(0);

        if (first != null) {

            if(flagForCreateNewStroke){
                cuttentStroke = new Stroke(Color.parseColor(currentStroke_.color), (float)currentStroke_.width);
                cuttentStroke.path.moveTo((float) (first.x * getWidth()), (float) (first.y * getHeight()));
                strokes.add(cuttentStroke);
                setFlagForCreateNewStroke();
            }


//            if(currentStroke_.width >= 10){
//                currentStroke_.points.add(new Current_Point(currentStroke_.points.get(0).x + currentStroke_.points.get(1).x  , currentStroke_.points.get(0).y + currentStroke_.points.get(1).y ));
//            }

            for (Current_Point p : currentStroke_.points) {
                cuttentStroke.path.lineTo((float) (p.x * getWidth()), (float) (p.y * getHeight()));
            }
            invalidate();


        }

    }

    public void setHub(HubConnection hub) {
        this.hub = hub;
    }

    public void setExecutor(ExecutorService executor) {
        this.executor = executor;
    }

    public void setFlagForCreateNewStroke() {
        this.flagForCreateNewStroke = !this.flagForCreateNewStroke;
    }
}
