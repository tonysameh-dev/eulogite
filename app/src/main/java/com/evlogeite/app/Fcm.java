package com.evlogeite.app;
import android.app.*;import android.content.*;import android.os.Build;
import com.google.firebase.messaging.*;
public class Fcm extends FirebaseMessagingService{
 @Override public void onMessageReceived(RemoteMessage m){
  String t=m.getData().get("title"),b=m.getData().get("body");
  if(m.getNotification()!=null){if(t==null)t=m.getNotification().getTitle();if(b==null)b=m.getNotification().getBody();}
  if(b==null)return;if(t==null)t="سبحوه";
  Sched.channel(this);
  NotificationManager nm=(NotificationManager)getSystemService(NOTIFICATION_SERVICE);
  Notification.Builder nb=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,"daily_verse"):new Notification.Builder(this);
  PendingIntent pi=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0);
  nb.setSmallIcon(R.drawable.ic_stat).setContentTitle(t).setContentText(b).setStyle(new Notification.BigTextStyle().bigText(b)).setContentIntent(pi).setAutoCancel(true);
  nm.notify(2,nb.build());}
}
