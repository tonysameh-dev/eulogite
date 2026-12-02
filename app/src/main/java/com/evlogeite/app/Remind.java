package com.evlogeite.app;
import android.content.*;
public class Remind extends BroadcastReceiver{
 @Override public void onReceive(Context c,Intent i){
  try{Sched.show(c,"سبحوه","حان وقت خلوتك اليوم: آية وتأمل وصلاة",1);}finally{Sched.next(c);}
 }
}
