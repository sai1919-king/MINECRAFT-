package com.blockworld.game;
import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.MotionEvent;
import android.widget.*;
import android.view.View;
public class MainActivity extends Activity {
 GameView game; TextView title; boolean creative=true;
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894|1024|512|4096);
  FrameLayout root=new FrameLayout(this);game=new GameView(this);root.addView(game);
  LinearLayout top=new LinearLayout(this);top.setPadding(12,6,12,6);top.setGravity(Gravity.CENTER_VERTICAL);top.setBackgroundColor(0x660b1724);
  title=new TextView(this);title.setText("BLOCK WORLD  •  CREATIVE");title.setTextColor(-1);title.setTextSize(16);top.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  Button mode=btn("MODE");mode.setOnClickListener(v->{creative=!creative;title.setText("BLOCK WORLD  •  "+(creative?"CREATIVE":"SURVIVAL"));game.renderer.creative=creative;});top.addView(mode);
  root.addView(top,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
  LinearLayout bottom=new LinearLayout(this);bottom.setGravity(Gravity.CENTER);bottom.setPadding(6,4,6,8);bottom.setBackgroundColor(0x550b1724);
  Button br=btn("BREAK"),pl=btn("PLACE"),sv=btn("SAVE"),ld=btn("LOAD");
  br.setOnClickListener(v->game.renderer.edit(false));pl.setOnClickListener(v->game.renderer.edit(true));
  sv.setOnClickListener(v->{game.renderer.save(this);toast("World saved");});ld.setOnClickListener(v->{game.renderer.load(this);toast("World loaded");});
  bottom.addView(br);bottom.addView(pl);bottom.addView(sv);bottom.addView(ld);root.addView(bottom,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));setContentView(root);
 }
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(11);b.setTextColor(-1);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xff276c70));return b;}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 @Override protected void onPause(){super.onPause();if(game!=null)game.onPause();}
 @Override protected void onResume(){super.onResume();if(game!=null)game.onResume();}
 static class GameView extends android.opengl.GLSurfaceView{
  final GameRenderer renderer;float x,y;
  GameView(Activity a){super(a);setEGLContextClientVersion(2);renderer=new GameRenderer(a);setRenderer(renderer);setRenderMode(RENDERMODE_CONTINUOUSLY);}
  @Override public boolean onTouchEvent(MotionEvent e){if(e.getAction()==0){x=e.getX();y=e.getY();return true;}if(e.getAction()==2){float dx=e.getX()-x,dy=e.getY()-y;renderer.look(dx*.004f,dy*.004f);x=e.getX();y=e.getY();return true;}return true;}
 }
}
