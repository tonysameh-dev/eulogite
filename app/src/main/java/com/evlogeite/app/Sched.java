package com.evlogeite.app;
import android.app.*;import android.content.*;import android.os.Build;import java.util.Calendar;
public class Sched{
 static PendingIntent pi(Context c){return PendingIntent.getBroadcast(c,7,new Intent(c,Remind.class),PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));}
 public static void set(Context c,int h,int m,boolean on){
  c.getSharedPreferences("rem",0).edit().putInt("h",h).putInt("m",m).putBoolean("on",on).apply();
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  am.cancel(pi(c));
  if(on)next(c);
 }
 public static void next(Context c){
  SharedPreferences p=c.getSharedPreferences("rem",0);if(!p.getBoolean("on",false))return;
  Calendar k=Calendar.getInstance();k.set(Calendar.HOUR_OF_DAY,p.getInt("h",7));k.set(Calendar.MINUTE,p.getInt("m",30));k.set(Calendar.SECOND,0);k.set(Calendar.MILLISECOND,0);
  if(k.getTimeInMillis()<=System.currentTimeMillis()+5000)k.add(Calendar.DAY_OF_MONTH,1);
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  PendingIntent show=PendingIntent.getActivity(c,8,new Intent(c,MainActivity.class),Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0);
  try{am.setAlarmClock(new AlarmManager.AlarmClockInfo(k.getTimeInMillis(),show),pi(c));}
  catch(Throwable e){try{if(Build.VERSION.SDK_INT>=23)am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,k.getTimeInMillis(),pi(c));else am.set(AlarmManager.RTC_WAKEUP,k.getTimeInMillis(),pi(c));}catch(Throwable e2){}}
 }
 public static void channel(Context c){
  if(Build.VERSION.SDK_INT>=26){NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
   nm.createNotificationChannel(new NotificationChannel("daily_verse","آية اليوم",NotificationManager.IMPORTANCE_HIGH));
   nm.createNotificationChannel(new NotificationChannel("khalwa2","تذكير الخلوة",NotificationManager.IMPORTANCE_HIGH));}
 }
 public static void show(Context c,String t,String b,int id){
  channel(c);NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
  Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,"khalwa2"):new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH);
  PendingIntent pi=PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0);
  nb.setSmallIcon(R.drawable.ic_stat).setContentTitle(t).setContentText(b).setStyle(new Notification.BigTextStyle().bigText(b)).setContentIntent(pi).setAutoCancel(true);
  nm.notify(id,nb.build());
 }
}
