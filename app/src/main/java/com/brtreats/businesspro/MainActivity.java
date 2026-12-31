package com.brtreats.businesspro;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.print.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    EditText customer, phone, address, amount, paid;
    Spinner meal;
    TextView balance, status;
    ImageView logo;
    String[] meals = {"Lunch", "Dinner", "Lunch + Dinner together"};

    int dp(int n) { return (int)(n * getResources().getDisplayMetrics().density); }

    TextView label(String s, int z) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(z); t.setTextColor(Color.rgb(35,48,62));
        t.setPadding(0, dp(7), 0, dp(7)); return t;
    }

    EditText field(String s, boolean number) {
        EditText e = new EditText(this); e.setHint(s); e.setSingleLine(true);
        if (number) e.setInputType(8194); return e;
    }

    public void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sc = new ScrollView(this);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1); l.setPadding(dp(20),dp(18),dp(20),dp(24));
        l.setBackgroundColor(Color.rgb(248,249,251)); sc.addView(l); setContentView(sc);

        logo = new ImageView(this);
        logo.setImageResource(com.brtreats.businesspro.R.drawable.brt_logo);
        logo.setAdjustViewBounds(true);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(190),dp(190));
        lp.gravity = Gravity.CENTER; logo.setLayoutParams(lp); l.addView(logo);

        TextView h = label("B. R. TREATS",27); h.setTypeface(null,1);
        h.setTextColor(Color.rgb(20,65,105)); h.setGravity(Gravity.CENTER); l.addView(h);
        TextView sub = label("BUSINESS PRO 2.0  |  Tiffin Service",15);
        sub.setGravity(Gravity.CENTER); l.addView(sub);
        l.addView(label("Tiffin Invoice",21));

        customer=field("Customer name",false); phone=field("Mobile number",false);
        address=field("Address",false); l.addView(customer); l.addView(phone); l.addView(address);
        l.addView(label("Meal type",15)); meal=new Spinner(this);
        meal.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,meals)); l.addView(meal);
        amount=field("Invoice amount (₹)",true); paid=field("Amount received (₹)",true);
        l.addView(amount); l.addView(paid); balance=label("Balance due: ₹0.00",18); l.addView(balance);
        Button calc=new Button(this); calc.setText("Calculate balance"); l.addView(calc);
        calc.setOnClickListener(v->calculate());
        Button pdf=new Button(this); pdf.setText("Generate PDF and Print"); l.addView(pdf);
        pdf.setOnClickListener(v->createPdf());
        status=label("Works offline. Invoice preview and balance calculation.",13); l.addView(status);
    }

    double val(EditText e) {
        try { return Double.parseDouble(e.getText().toString()); }
        catch(Exception x) { return 0; }
    }

    void calculate() {
        balance.setText(String.format(Locale.US,"Balance due: ₹%.2f",val(amount)-val(paid)));
    }

    void createPdf() {
        if(customer.getText().toString().trim().isEmpty() || amount.getText().toString().trim().isEmpty()) {
            new AlertDialog.Builder(this).setMessage("Enter customer name and invoice amount.")
                .setPositiveButton("OK",null).show(); return;
        }
        calculate();
        PdfDocument d=new PdfDocument();
        PdfDocument.Page p=d.startPage(new PdfDocument.PageInfo.Builder(595,842,1).create());
        Canvas c=p.getCanvas(); Paint a=new Paint(3);
        try {
            Bitmap bmp=BitmapFactory.decodeResource(getResources(),R.drawable.brt_logo);
            if(bmp!=null) {
                float scale=Math.min(220f/bmp.getWidth(),170f/bmp.getHeight());
                float w=bmp.getWidth()*scale, h=bmp.getHeight()*scale;
                c.drawBitmap(bmp,null,new RectF((595-w)/2f,18,(595+w)/2f,18+h),a);
            }
        } catch(Exception ignored) {}
        a.setColor(Color.rgb(20,65,105)); a.setTextSize(24);
        a.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
        c.drawText("B. R. TREATS",40,220,a);
        a.setColor(Color.DKGRAY); a.setTextSize(15); a.setTypeface(Typeface.DEFAULT);
        String[] rows={"TIFFIN SERVICE INVOICE",
            "Date: "+new SimpleDateFormat("dd MMM yyyy",Locale.getDefault()).format(new Date()),
            "Customer: "+customer.getText(),"Phone: "+phone.getText(),"Address: "+address.getText(),
            "Meal: "+meal.getSelectedItem(),"Invoice amount: Rs. "+val(amount),
            "Received: Rs. "+val(paid),"Balance due: Rs. "+(val(amount)-val(paid)),
            "Thank you for choosing B. R. Treats!"};
        int y=270; for(String s:rows) { c.drawText(s,40,y,a); y+=36; }
        d.finishPage(p);
        try {
            File f=new File(getExternalFilesDir(null),"BRT_Invoice_"+System.currentTimeMillis()+".pdf");
            FileOutputStream o=new FileOutputStream(f); d.writeTo(o); o.close(); d.close();
            PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
            pm.print("BRT Invoice",new PrintDocumentAdapter() {
                public void onLayout(PrintAttributes oldA,PrintAttributes newA,CancellationSignal cs,LayoutResultCallback cb,Bundle ex) {
                    cb.onLayoutFinished(new PrintDocumentInfo.Builder(f.getName())
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(1).build(),true);
                }
                public void onWrite(PageRange[] pages,ParcelFileDescriptor dest,CancellationSignal cs,WriteResultCallback cb) {
                    try(InputStream in=new FileInputStream(f); OutputStream out=new FileOutputStream(dest.getFileDescriptor())) {
                        byte[] b=new byte[8192]; int n;
                        while((n=in.read(b))>0) out.write(b,0,n);
                        cb.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                    } catch(Exception e) { cb.onWriteFailed(e.toString()); }
                }
            },null);
            status.setText("PDF generated with B. R. Treats logo. Print preview opened.");
        } catch(Exception e) { d.close(); status.setText("PDF error: "+e.getMessage()); }
    }
}