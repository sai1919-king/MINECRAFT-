package com.blockworld.game;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.*;
import android.graphics.Canvas;
import android.graphics.Paint;

public class MainActivity extends Activity {
    GameView game;
    TextView status;
    boolean creative = true;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(5894|1024|512|4096);
        FrameLayout root = new FrameLayout(this);
        game = new GameView(this);
        root.addView(game);

        // Fixed center crosshair overlay for aiming and block placement.
        Crosshair crosshair = new Crosshair();
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(dp(34),dp(34),Gravity.CENTER);
        root.addView(crosshair,cp);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setPadding(12,5,12,5);
        top.setBackgroundColor(0x990b1724);
        status = label("BLOCK WORLD  •  CREATIVE",15);
        top.addView(status,new LinearLayout.LayoutParams(0,-2,1));
        addButton(top,"CHAT",v->toast("Chat coming soon"));
        addButton(top,"EMOTE",v->toast("Emotes coming soon"));
        addButton(top,"MENU",v->{
            new android.app.AlertDialog.Builder(this).setTitle("Block World")
              .setItems(new String[]{"Creative / Survival","Save world","Load world","Resume"},(d,w)->{
                if(w==0){creative=!creative;game.renderer.creative=creative;status.setText("BLOCK WORLD  •  "+(creative?"CREATIVE":"SURVIVAL"));}
                if(w==1){game.renderer.save(this);toast("World saved");}
                if(w==2){game.renderer.load(this);toast("World loaded");}
              }).show();
        });
        root.addView(top,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));

        // Left thumb joystick
        Joystick stick = new Joystick();
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(dp(112),dp(112),Gravity.BOTTOM|Gravity.LEFT);
        sp.setMargins(dp(14),0,0,dp(18));
        root.addView(stick,sp);

        // Right-side action cluster
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        actions.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams ap = new FrameLayout.LayoutParams(-2,-2,Gravity.RIGHT|Gravity.BOTTOM);
        ap.setMargins(0,0,dp(10),dp(14));
        root.addView(actions,ap);
        LinearLayout row1 = new LinearLayout(this); row1.setGravity(Gravity.CENTER);
        addButton(row1,"JUMP",v->game.renderer.jump());
        addButton(row1,"SPRINT",v->game.renderer.sprinting=!game.renderer.sprinting);
        addButton(row1,"SNEAK",v->game.renderer.sneaking=!game.renderer.sneaking);
        actions.addView(row1);
        LinearLayout row2 = new LinearLayout(this); row2.setGravity(Gravity.CENTER);
        addButton(row2,"HIT",v->game.renderer.edit(false));
        addButton(row2,"USE / PLACE",v->game.renderer.edit(true));
        addButton(row2,"BAG",v->toast("Inventory coming soon"));
        actions.addView(row2);

        LinearLayout hotbar = new LinearLayout(this);
        hotbar.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
        hp.setMargins(dp(150),0,dp(190),dp(5));
        root.addView(hotbar,hp);
        for(int i=0;i<8;i++){
            final int slot=i;
            Button bslot=btn(""+(i+1));
            bslot.setMinWidth(dp(28)); bslot.setMinHeight(dp(32)); bslot.setPadding(0,0,0,0);
            bslot.setOnClickListener(v->{game.renderer.selectedBlock=slot%3+1;});
            hotbar.addView(bslot);
        }
        setContentView(root);
    }

    int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(size);return t;}
    Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(9);b.setTextColor(Color.WHITE);b.setAllCaps(false);b.setMinWidth(0);b.setMinHeight(dp(34));b.setPadding(dp(4),0,dp(4),0);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xdd245b55));return b;}
    void addButton(LinearLayout row,String text,View.OnClickListener click){Button b=btn(text);b.setOnClickListener(click);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,dp(36));bp.setMargins(dp(2),dp(1),dp(2),dp(1));row.addView(b,bp);}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    @Override protected void onPause(){super.onPause();if(game!=null)game.onPause();}
    @Override protected void onResume(){super.onResume();if(game!=null)game.onResume();}

    class Crosshair extends View {
        Paint p=new Paint(3);
        Crosshair(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_SOFTWARE,null);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float x=getWidth()/2f,y=getHeight()/2f;
            p.setColor(0xcc101820);p.setStrokeWidth(dp(3));p.setStrokeCap(Paint.Cap.ROUND);
            c.drawLine(x-dp(7),y,x+dp(7),y,p);c.drawLine(x,y-dp(7),x,y+dp(7),p);
            p.setColor(Color.WHITE);p.setStrokeWidth(dp(1.4f));
            c.drawLine(x-dp(7),y,x+dp(7),y,p);c.drawLine(x,y-dp(7),x,y+dp(7),p);
        }
    }

    class Joystick extends View {
        Paint p=new Paint(3); float cx,cy,knobX,knobY; boolean active;
        Joystick(){super(MainActivity.this);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);cx=getWidth()/2f;cy=getHeight()/2f;
            p.setColor(0x665c7180);c.drawCircle(cx,cy,Math.min(cx,cy)-3,p);
            p.setColor(0xaae8f4ef);c.drawCircle(active?knobX:cx,active?knobY:cy,dp(18),p);
            p.setColor(0x6684d6a2);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));c.drawCircle(cx,cy,Math.min(cx,cy)-3,p);p.setStyle(Paint.Style.FILL);
        }
        @Override public boolean onTouchEvent(MotionEvent e){
            float dx=e.getX()-cx,dy=e.getY()-cy,lim=Math.min(cx,cy)-dp(24),len=(float)Math.hypot(dx,dy);
            if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){active=false;game.renderer.setMove(0,0);invalidate();return true;}
            active=true;if(len>lim){dx*=lim/len;dy*=lim/len;}
            knobX=cx+dx;knobY=cy+dy;game.renderer.setMove(dx/lim,-dy/lim);invalidate();return true;
        }
    }

    static class GameView extends android.opengl.GLSurfaceView {
        final GameRenderer renderer; float lastX,lastY;
        GameView(Activity a){super(a);setEGLContextClientVersion(2);renderer=new GameRenderer(a);setRenderer(renderer);setRenderMode(RENDERMODE_CONTINUOUSLY);}
        @Override public boolean onTouchEvent(MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_DOWN){lastX=e.getX();lastY=e.getY();return true;}
            if(e.getAction()==MotionEvent.ACTION_MOVE){float dx=e.getX()-lastX,dy=e.getY()-lastY;renderer.look(dx*.004f,dy*.004f);lastX=e.getX();lastY=e.getY();return true;}
            return true;
        }
    }
}
