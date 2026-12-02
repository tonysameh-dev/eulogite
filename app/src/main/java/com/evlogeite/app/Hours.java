package com.evlogeite.app;
import android.app.*;import android.content.*;import android.os.Build;import java.util.Calendar;
public class Hours extends BroadcastReceiver{
 static final int[] HH={6,9,12,15,17,21};
 static final String[] HN={"باكر","الثالثة","السادسة","التاسعة","الغروب","النوم"};
 static final int[] PH={9,11,13,15,17,19,21};
 static String day(){Calendar k=Calendar.getInstance();return k.get(Calendar.YEAR)+"-"+k.get(Calendar.MONTH)+"-"+k.get(Calendar.DAY_OF_MONTH);}
 static PendingIntent pi(Context c,String t,int i,int h){Intent n=new Intent(c,Hours.class);n.setAction("ev."+t+i);n.putExtra("t",t).putExtra("i",i).putExtra("h",h);
  return PendingIntent.getBroadcast(c,t.equals("h")?100+i:200+i,n,PendingIntent.FLAG_UPDATE_CURRENT|(Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0));}
 static void arm(Context c,String t,int i,int h){
  Calendar k=Calendar.getInstance();k.set(Calendar.HOUR_OF_DAY,h);k.set(Calendar.MINUTE,0);k.set(Calendar.SECOND,0);k.set(Calendar.MILLISECOND,0);
  if(k.getTimeInMillis()<=System.currentTimeMillis()+5000)k.add(Calendar.DAY_OF_MONTH,1);
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);PendingIntent p=pi(c,t,i,h);
  try{PendingIntent show=PendingIntent.getActivity(c,8,new Intent(c,MainActivity.class),Build.VERSION.SDK_INT>=23?PendingIntent.FLAG_IMMUTABLE:0);am.setAlarmClock(new AlarmManager.AlarmClockInfo(k.getTimeInMillis(),show),p);}
  catch(Throwable e){try{if(Build.VERSION.SDK_INT>=23)am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,k.getTimeInMillis(),p);else am.set(AlarmManager.RTC_WAKEUP,k.getTimeInMillis(),p);}catch(Throwable e2){}}
 }
 public static void sync(Context c){
  SharedPreferences p=c.getSharedPreferences("hrs",0);AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
  for(int i=0;i<HH.length;i++){am.cancel(pi(c,"h",i,HH[i]));if(p.getBoolean("hon",false))arm(c,"h",i,HH[i]);}
  boolean pl=p.getBoolean("pon",false)&&p.getBoolean("pact",false);
  for(int i=0;i<PH.length;i++){am.cancel(pi(c,"p",i,PH[i]));if(pl)arm(c,"p",i,PH[i]);}
 }
 public static void set(Context c,boolean hon,boolean pon,boolean pact,boolean pdone){
  c.getSharedPreferences("hrs",0).edit().putBoolean("hon",hon).putBoolean("pon",pon).putBoolean("pact",pact).putString("pd",pdone?day():"").apply();sync(c);}
 @Override public void onReceive(Context c,Intent in){
  String t=in.getStringExtra("t");int i=in.getIntExtra("i",0),h=in.getIntExtra("h",0);if(t==null)return;
  try{SharedPreferences p=c.getSharedPreferences("hrs",0);
   if(t.equals("h")){if(p.getBoolean("hon",false))Sched.show(c,"سبحوه","حان وقت صلاة "+HN[i],10+i);}
   else if(p.getBoolean("pon",false)&&p.getBoolean("pact",false)&&!day().equals(p.getString("pd","")))Sched.show(c,"سبحوه","قراءة اليوم في خطتك لسه ما اتممتش. دقائق قليلة وتخلصها.",30);
  }finally{arm(c,t,i,h);}
 }
}
