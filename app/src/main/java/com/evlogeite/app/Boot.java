package com.evlogeite.app;
import android.content.*;
public class Boot extends BroadcastReceiver{
 @Override public void onReceive(Context c,Intent i){
  SharedPreferences p=c.getSharedPreferences("rem",0);
  if(p.getBoolean("on",false))Sched.set(c,p.getInt("h",7),p.getInt("m",30),true);Hours.sync(c);}
}
