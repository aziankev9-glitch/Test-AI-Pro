package com.testai.pro;
import android.app.*;import android.os.*;import android.content.*;import android.graphics.PixelFormat;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
public class BubbleService extends Service {
WindowManager wm; TextView bubble; WindowManager.LayoutParams lp;
public IBinder onBind(Intent i){return null;}
public int onStartCommand(Intent i,int flags,int id){
NotificationManager nm=getSystemService(NotificationManager.class);
if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel("helper","Помощник",NotificationManager.IMPORTANCE_LOW));
PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,BubbleService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE);
if(i!=null&&"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
Notification.Builder n=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"helper"):new Notification.Builder(this);
startForeground(2,n.setContentTitle("Test AI Pro").setContentText("Помощник включён").setSmallIcon(android.R.drawable.ic_menu_help).addAction(android.R.drawable.ic_menu_close_clear_cancel,"Выключить",stop).build());
if(bubble!=null)return START_NOT_STICKY;
wm=getSystemService(WindowManager.class);bubble=new TextView(this);bubble.setText("AI");bubble.setTextColor(-1);bubble.setTextSize(18);bubble.setGravity(Gravity.CENTER);GradientDrawable bg=new GradientDrawable();bg.setColor(0xff7952de);bg.setShape(GradientDrawable.OVAL);bubble.setBackground(bg);
int s=(int)(48*getResources().getDisplayMetrics().density);
lp=new WindowManager.LayoutParams(s,s,Build.VERSION.SDK_INT>=26?2038:2002,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.LEFT;lp.x=10;lp.y=250;
bubble.setOnTouchListener(new View.OnTouchListener(){float x,y;int a,b;boolean moved;public boolean onTouch(View v,android.view.MotionEvent e){switch(e.getAction()){case 0:x=e.getRawX();y=e.getRawY();a=lp.x;b=lp.y;moved=false;return true;case 2:if(Math.abs(e.getRawX()-x)+Math.abs(e.getRawY()-y)>12)moved=true;if(moved){lp.x=a+(int)(e.getRawX()-x);lp.y=b+(int)(e.getRawY()-y);wm.updateViewLayout(bubble,lp);}return true;case 1:if(!moved){if(ReaderService.active!=null){ReaderService.active.analyze(true);return true;}Intent t=new Intent(BubbleService.this,CaptureActivity.class);t.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(t);}return true;}return true;}});
try{wm.addView(bubble,lp);}catch(Exception e){bubble=null;stopSelf();}return START_NOT_STICKY;}
public void onDestroy(){if(bubble!=null)wm.removeView(bubble);super.onDestroy();}
}