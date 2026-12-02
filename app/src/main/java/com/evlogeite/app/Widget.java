package com.evlogeite.app;
import android.os.Bundle;import android.app.PendingIntent;import android.appwidget.*;import android.content.*;import android.graphics.*;import android.text.*;import android.util.Base64;import android.widget.RemoteViews;import org.json.*;import java.util.*;
public class Widget extends AppWidgetProvider{
 static final int[][] TH={{0xFF17382a,0xFF0e281d},{0xFF2a1d12,0xFF140d08},{0xFF1c2a4a,0xFF0a1020},{0xFF2d3f66,0xFF9a5b4a},{0xFFf4ecd8,0xFFe8dcc0},{0xFF2a3a2a,0xFF161f16},{0xFF5a1a24,0xFF2c0a10},{0xFF17382a,0xFF0e281d}};
 public static void save(Context c,String json){c.getSharedPreferences("wd",0).edit().putString("j",json).apply();refresh(c);}
 public static void refresh(Context c){try{AppWidgetManager m=AppWidgetManager.getInstance(c);int[] ids=m.getAppWidgetIds(new ComponentName(c,Widget.class));for(int id:ids)upd(c,m,id);}catch(Throwable e){}}
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){for(int id:ids)upd(c,m,id);}
 @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle o){upd(c,m,id);}
 static void upd(Context c,AppWidgetManager m,int id){
  RemoteViews rv=new RemoteViews(c.getPackageName(),R.layout.widget);
  try{
   Bundle o=m.getAppWidgetOptions(id);float d=c.getResources().getDisplayMetrics().density;
   int w=(int)(Math.max(o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250),150)*d),h=(int)(Math.max(o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,110),80)*d);
   if(w>900){h=h*900/w;w=900;}
   rv.setImageViewBitmap(R.id.wimg,render(c,w,h));
  }catch(Throwable e){}
  Intent i=new Intent(c,MainActivity.class);rv.setOnClickPendingIntent(R.id.wroot,PendingIntent.getActivity(c,0,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
  m.updateAppWidget(id,rv);
 }
 static Bitmap render(Context c,int w,int h)throws Exception{
  JSONObject j=new JSONObject(c.getSharedPreferences("wd",0).getString("j","{}"));
  Calendar cal=Calendar.getInstance();String key=String.format(Locale.US,"%04d-%02d-%02d",cal.get(Calendar.YEAR),cal.get(Calendar.MONTH)+1,cal.get(Calendar.DAY_OF_MONTH));
  JSONObject days=j.optJSONObject("days");JSONArray v=days==null?null:days.optJSONArray(key);
  String text=v!=null?v.getString(0):"افتح تطبيق سبحوه لعرض آية اليوم",ref=v!=null?v.getString(1):"",cop=v!=null&&v.length()>2?v.getString(2):"";
  int th=Math.max(0,Math.min(7,j.optInt("theme",0))),fs=j.optInt("fs",1),dim=j.optInt("dim",1);boolean sc=j.optBoolean("cop",true),sg=j.optBoolean("gre",true);
  Bitmap b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);Canvas cv=new Canvas(b);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  float r=Math.min(w,h)*0.08f;Path clip=new Path();clip.addRoundRect(new RectF(0,0,w,h),r,r,Path.Direction.CW);cv.clipPath(clip);
  String ph=j.optString("photo","");Bitmap pb=null;
  if(th==7&&ph.length()>10){try{byte[] bb=Base64.decode(ph,Base64.DEFAULT);pb=BitmapFactory.decodeByteArray(bb,0,bb.length);}catch(Throwable e){}}
  if(pb!=null){float s=Math.max((float)w/pb.getWidth(),(float)h/pb.getHeight());Matrix mx=new Matrix();mx.postScale(s,s);mx.postTranslate((w-pb.getWidth()*s)/2,(h-pb.getHeight()*s)/2);cv.drawBitmap(pb,mx,p);int a=new int[]{70,130,190}[Math.max(0,Math.min(2,dim))];p.setColor(Color.argb(a,0,0,0));cv.drawRect(0,0,w,h,p);}
  else{p.setShader(new LinearGradient(0,0,w,h,TH[th][0],TH[th][1],Shader.TileMode.CLAMP));cv.drawRect(0,0,w,h,p);p.setShader(null);}
  boolean light=th==4;int ink=light?0xFF1f3a2c:0xFFFFFFFF,gold=light?0xFF8a6a1f:0xFFe3c36e;
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2,w/300f));p.setColor(gold&0x66FFFFFF|0x66000000);cv.drawRoundRect(new RectF(w*0.02f,w*0.02f,w*0.98f,h-w*0.02f),r*0.8f,r*0.8f,p);p.setStyle(Paint.Style.FILL);
  float pad=w*0.07f;StringBuilder hd=new StringBuilder("آية اليوم");
  if(sc&&cop.length()>0)hd.append("  •  ").append(cop);
  if(sg){hd.append("  •  ").append(cal.get(Calendar.DAY_OF_MONTH)).append("/").append(cal.get(Calendar.MONTH)+1);}
  TextPaint tp=new TextPaint(Paint.ANTI_ALIAS_FLAG);tp.setColor(gold);tp.setTextSize(h*0.09f);tp.setFakeBoldText(true);
  StaticLayout hl=new StaticLayout(hd.toString(),tp,(int)(w-2*pad),Layout.Alignment.ALIGN_OPPOSITE,1f,0,false);cv.save();cv.translate(pad,h*0.08f);hl.draw(cv);cv.restore();
  float base=new float[]{0.085f,0.10f,0.12f}[Math.max(0,Math.min(2,fs))]*h;
  TextPaint vp=new TextPaint(Paint.ANTI_ALIAS_FLAG);vp.setColor(ink);float avail=h*0.58f;StaticLayout vl;float sz=base;
  while(true){vp.setTextSize(sz);vl=new StaticLayout("«"+text+"»",vp,(int)(w-2*pad),Layout.Alignment.ALIGN_CENTER,1.25f,0,false);if(vl.getHeight()<=avail||sz<h*0.045f)break;sz*=0.92f;}
  cv.save();cv.translate(pad,h*0.2f+(avail-vl.getHeight())/2f);vl.draw(cv);cv.restore();
  TextPaint rp=new TextPaint(Paint.ANTI_ALIAS_FLAG);rp.setColor(gold);rp.setTextSize(h*0.085f);rp.setFakeBoldText(true);
  StaticLayout rl=new StaticLayout(ref,rp,(int)(w-2*pad),Layout.Alignment.ALIGN_OPPOSITE,1f,0,false);cv.save();cv.translate(pad,h*0.88f-rl.getHeight());cv.restore();
  cv.save();cv.translate(pad,h-rl.getHeight()-h*0.07f);rl.draw(cv);cv.restore();
  return b;
 }
}
