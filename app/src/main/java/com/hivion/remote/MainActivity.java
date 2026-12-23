package com.hivion.remote;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import java.util.*;

public class MainActivity extends Activity {
    private ConsumerIrManager ir;
    private TextView status;
    private final int BG = Color.rgb(13, 22, 32);
    private final int CARD = Color.rgb(27, 40, 54);
    private final int ACCENT = Color.rgb(53, 198, 165);
    // Hivion_SAT archive: NEC-family timing, 38 kHz, 16-bit pre-data 0x0202 + 16-bit key.
    // These codes are a candidate set and must be confirmed on the user's exact receiver.
    private final Map<String,Integer> codes = new HashMap<>();

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        ir = (ConsumerIrManager)getSystemService(Context.CONSUMER_IR_SERVICE);
        add("POWER",0x50AF); add("MUTE",0x30CF); add("TV/SAT",0xF00F);
        add("0",0x00FF); add("1",0x807F); add("2",0x40BF); add("3",0xC03F);
        add("4",0x20DF); add("5",0xA05F); add("6",0x609F); add("7",0xE01F);
        add("8",0x10EF); add("9",0x906F);
        add("MENU",0x02FD); add("EPG",0x58A7); add("INFO",0x42BD);
        add("EXIT",0x827D); add("OK",0xB04F); add("UP",0xD02F);
        add("DOWN",0x708F); add("LEFT",0x08F7); add("RIGHT",0x8877);
        add("TV/RADIO",0x38C7); add("A/B",0xA857);
        add("CH−",0x7887); add("CH+",0xF807);
        add("RED",0x6897); add("GREEN",0xE817); add("YELLOW",0x18E7); add("BLUE",0x9867);
        add("FAV",0xE21D); add("RECALL",0xC23D); add("FUNC",0x629D);
        add("TIMER",0x48B7); add("AUDIO",0xC837); add("LANG",0xD827); add("TEXT",0x28D7); add("A-Z",0x22DD);
        buildUi();
    }
    private void add(String k,int v){ codes.put(k,v); }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setPadding(18,18,18,24); root.setBackgroundColor(BG);
        scroll.addView(root);
        TextView title = new TextView(this); title.setText("HIVION 9800"); title.setTextColor(Color.WHITE);
        title.setTextSize(25); title.setTypeface(null,Typeface.BOLD); title.setGravity(Gravity.CENTER);
        root.addView(title, lp(-1,52));
        TextView subtitle = new TextView(this); subtitle.setText("FULL HD PVR  •  IR REMOTE");
        subtitle.setTextColor(ACCENT); subtitle.setTextSize(12); subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle, lp(-1,26));

        status = new TextView(this); status.setTextColor(Color.WHITE); status.setTextSize(13);
        status.setGravity(Gravity.CENTER); status.setPadding(10,12,10,12);
        status.setBackground(round(CARD,14)); root.addView(status, lp(-1,-2));
        refreshStatus();

        LinearLayout power = row(root);
        addButton(power,"⏻  POWER", "POWER", ACCENT, 1.3f);
        addButton(power,"MUTE","MUTE",CARD,1f);
        addButton(power,"TV/SAT","TV/SAT",CARD,1f);

        section(root,"التنقل");
        LinearLayout nav = new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setOrientation(LinearLayout.VERTICAL);
        root.addView(nav, lp(-1,-2));
        addButton(nav,"▲","UP",CARD,1f);
        LinearLayout mid = row(nav);
        addButton(mid,"◀","LEFT",CARD,1f); addButton(mid,"OK","OK",ACCENT,1.2f); addButton(mid,"▶","RIGHT",CARD,1f);
        addButton(nav,"▼","DOWN",CARD,1f);

        section(root,"القنوات والصوت");
        LinearLayout r1=row(root); addButton(r1,"CH +","CH+",CARD,1f); addButton(r1,"CH −","CH−",CARD,1f);
        LinearLayout r2=row(root); addButton(r2,"VOL + / A-B","A/B",CARD,1f); addButton(r2,"VOL − / TV-RADIO","TV/RADIO",CARD,1f);

        section(root,"الأرقام");
        String[][] nums={{"1","2","3"},{"4","5","6"},{"7","8","9"},{"","0",""}};
        for(String[] line:nums){ LinearLayout r=row(root); for(String n:line){ if(n.isEmpty()) addSpacer(r); else addButton(r,n,n,CARD,1f); } }

        section(root,"القوائم والوظائف");
        LinearLayout f1=row(root); addButton(f1,"MENU","MENU",CARD,1f); addButton(f1,"EXIT / BACK","EXIT",CARD,1f); addButton(f1,"INFO","INFO",CARD,1f);
        LinearLayout f2=row(root); addButton(f2,"EPG","EPG",CARD,1f); addButton(f2,"FAV","FAV",CARD,1f); addButton(f2,"RECALL","RECALL",CARD,1f);
        LinearLayout colors=row(root);
        addButton(colors,"أحمر","RED",Color.rgb(190,55,65),1f);
        addButton(colors,"أخضر","GREEN",Color.rgb(35,145,95),1f);
        addButton(colors,"أصفر","YELLOW",Color.rgb(190,145,30),1f);
        addButton(colors,"أزرق","BLUE",Color.rgb(45,105,190),1f);
        LinearLayout misc=row(root); addButton(misc,"AUDIO","AUDIO",CARD,1f); addButton(misc,"LANG","LANG",CARD,1f); addButton(misc,"TEXT","TEXT",CARD,1f);
        LinearLayout misc2=row(root); addButton(misc2,"TIMER","TIMER",CARD,1f); addButton(misc2,"FUNC","FUNC",CARD,1f); addButton(misc2,"A-Z","A-Z",CARD,1f);

        TextView note = new TextView(this);
        note.setText("وجّه أعلى الهاتف نحو واجهة الرسيفر. الأكواد المرفقة مرشحة من قاعدة Hivion عامة وليست مؤكدة بعد لطراز 9800.");
        note.setTextColor(Color.LTGRAY); note.setTextSize(12); note.setGravity(Gravity.CENTER);
        note.setPadding(8,18,8,8); root.addView(note,lp(-1,-2));
        setContentView(scroll);
    }
    private void refreshStatus() {
        if (ir == null) status.setText("لا يمكن الوصول إلى مرسل IR في هذا الهاتف.");
        else if (!ir.hasIrEmitter()) status.setText("لم يكتشف Android مرسل أشعة تحت الحمراء.");
        else status.setText("مرسل IR جاهز • 38 kHz\nإذا لم يستجب الرسيفر جرّب توجيه أعلى الهاتف نحوه عن قرب.");
    }
    private LinearLayout row(LinearLayout parent) {
        LinearLayout r=new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); r.setGravity(Gravity.CENTER);
        parent.addView(r,lp(-1,62)); return r;
    }
    private void section(LinearLayout p,String s){
        TextView t=new TextView(this); t.setText(s); t.setTextColor(ACCENT); t.setTextSize(16);
        t.setTypeface(null,Typeface.BOLD); t.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);
        t.setPadding(4,14,4,4); p.addView(t,lp(-1,48));
    }
    private void addSpacer(LinearLayout r){ View v=new View(this); r.addView(v,new LinearLayout.LayoutParams(0,1,1f)); }
    private void addButton(LinearLayout parent,String label,String key,int color,float weight){
        TextView b=new TextView(this); b.setText(label); b.setTextColor(Color.WHITE); b.setTextSize(15);
        b.setTypeface(null,Typeface.BOLD); b.setGravity(Gravity.CENTER); b.setBackground(round(color,16));
        b.setClickable(true); b.setFocusable(true); b.setPadding(4,8,4,8);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,weight); p.setMargins(4,4,4,4);
        parent.addView(b,p); b.setOnClickListener(v->send(key));
    }
    private android.graphics.drawable.Drawable round(int c,int radius){
        GradientDrawable d=new GradientDrawable(); d.setColor(c); d.setCornerRadius(radius); return d;
    }
    private LinearLayout.LayoutParams lp(int w,int h){ return new LinearLayout.LayoutParams(w,h); }

    private void send(String key) {
        if (ir == null || !ir.hasIrEmitter()) { status.setText("مرسل IR غير متاح على الهاتف."); return; }
        Integer code=codes.get(key); if(code==null)return;
        try {
            int[] pattern = necExtended(0x0202, code);
            ir.transmit(38000, pattern);
            status.setText("تم إرسال: " + key + "  •  وجّه أعلى الهاتف نحو الرسيفر");
        } catch (Exception e) {
            status.setText("تعذّر الإرسال: " + e.getMessage());
        }
    }
    private int[] necExtended(int prefix,int command) {
        ArrayList<Integer> p=new ArrayList<>();
        p.add(9010); p.add(4358);
        long frame=(((long)prefix & 0xFFFFL)<<16) | (command & 0xFFFFL);
        for(int i=31;i>=0;i--){ p.add(615); p.add(((frame>>>i)&1)==1 ? 1583 : 432); }
        p.add(605); p.add(113072);
        int[] out=new int[p.size()]; for(int i=0;i<p.size();i++)out[i]=p.get(i);
        return out;
    }
}