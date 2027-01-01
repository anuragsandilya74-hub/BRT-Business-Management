package com.brtreats.businesspro;

import android.app.*;
import android.os.*;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.print.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import android.net.Uri;
import androidx.core.content.FileProvider;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.WriterException;
import org.json.*;
import java.io.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, body;
    TextView notice;
    EditText customerName, customerPhone, customerAddress;
    Spinner customerSpinner;
    final String PREF="brt_business_data";
    final String UPI_ID="9161078465@ybl";
    final String UPI_NAME="Anurag Tripathi";
    JSONArray customers, invoices, manufacturing;
    JSONObject attendance;
    final String[] plans={"Lunch + Dinner","Lunch only","Dinner only"};
    final double[] prices={3500,1700,1700};
    final String[] mealTypes={"Lunch","Dinner","Lunch + Dinner together"};

    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
    TextView text(String s,int size,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size);
        t.setTextColor(Color.rgb(35,48,62)); t.setPadding(0,dp(7),0,dp(7));
        if(bold)t.setTypeface(null,1); return t;
    }
    EditText edit(String hint,boolean numeric){
        EditText e=new EditText(this); e.setHint(hint); e.setSingleLine(true);
        if(numeric)e.setInputType(8194); return e;
    }
    Button button(String s,Runnable r){
        Button b=new Button(this); b.setText(s);
        b.setAllCaps(false); b.setTextColor(Color.WHITE);
        b.setTextSize(15); b.setTypeface(null,Typeface.BOLD);
        b.setPadding(dp(14),dp(12),dp(14),dp(12));
        android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{Color.rgb(13,110,125),Color.rgb(38,95,180)});
        bg.setCornerRadius(dp(14)); b.setBackground(bg);
        b.setElevation(dp(3));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.setMargins(0,dp(5),0,dp(5)); b.setLayoutParams(lp);
        b.setOnClickListener(v->r.run()); return b;
    }
    void add(View v){body.addView(v,new LinearLayout.LayoutParams(-1,-2));}
    void gap(){View v=new View(this);add(v);v.setLayoutParams(new LinearLayout.LayoutParams(1,dp(5)));}
    String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
    void load(){
        android.content.SharedPreferences p=getSharedPreferences(PREF,0);
        try{customers=new JSONArray(p.getString("customers","[]"));}catch(Exception e){customers=new JSONArray();}
        try{invoices=new JSONArray(p.getString("invoices","[]"));}catch(Exception e){invoices=new JSONArray();}
        try{manufacturing=new JSONArray(p.getString("manufacturing","[]"));}catch(Exception e){manufacturing=new JSONArray();}
        try{attendance=new JSONObject(p.getString("attendance","{}"));}catch(Exception e){attendance=new JSONObject();}
    }
    void save(){
        getSharedPreferences(PREF,0).edit().putString("customers",customers.toString())
          .putString("invoices",invoices.toString()).putString("manufacturing",manufacturing.toString())
          .putString("attendance",attendance.toString()).apply();
    }
    public void onCreate(Bundle b){
        super.onCreate(b); load(); showHome();
    }
    void shell(String title){
        ScrollView sc=new ScrollView(this);
        root=new LinearLayout(this);root.setOrientation(1);
        root.setPadding(dp(18),dp(14),dp(18),dp(24));root.setBackgroundColor(Color.rgb(239,246,250));
        sc.addView(root);setContentView(sc);
        ImageView headerLogo=new ImageView(this);
        try{headerLogo.setImageResource(R.drawable.brt_logo);}catch(Exception ignored){}
        headerLogo.setAdjustViewBounds(true);headerLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams logoLp=new LinearLayout.LayoutParams(dp(190),dp(125));logoLp.gravity=Gravity.CENTER;
        headerLogo.setContentDescription("B. R. Treats logo");
        root.addView(headerLogo,logoLp);
        TextView h=text("B. R. TREATS",25,true);h.setTextColor(Color.rgb(13,92,112));h.setGravity(Gravity.CENTER);addRoot(h);
        TextView sub=text("BUSINESS PRO 3.0  |  "+title,14,true);sub.setTextColor(Color.rgb(230,105,35));sub.setGravity(Gravity.CENTER);addRoot(sub);
        body=new LinearLayout(this);body.setOrientation(1);root.addView(body,new LinearLayout.LayoutParams(-1,-2));
        notice=text("",13,false);notice.setTextColor(Color.rgb(25,110,65));
    }
    void addRoot(View v){root.addView(v,new LinearLayout.LayoutParams(-1,-2));}
    void nav(){
        add(button("Home",()->showHome()));
        add(button("Present / Absent",()->showAttendance()));
        add(button("Invoicing",()->showInvoice()));
        add(button("Food Manufacturing",()->showManufacturing()));
    }
    void showHome(){
        shell("Home");
        TextView welcome=text("घर जैसा खाना उनके डोरस्टेप तक",18,true);welcome.setGravity(Gravity.CENTER);add(welcome);
        add(text("आपका बिजनेस डैशबोर्ड",17,true));
        add(button("1. Present / Absent",()->showAttendance()));
        add(button("2. Invoicing",()->showInvoice()));
        add(button("3. Food Manufacturing",()->showManufacturing()));
        add(button("Customers: "+customers.length()+"   |   Invoices: "+invoices.length()+"   |   Manufacturing entries: "+manufacturing.length(),()->showCustomers()));
        add(button("Customer List / Add Customer",()->showCustomers()));
        add(text("डेटा इस मोबाइल में अपने आप सेव होता है।",13,false));
    }
    void showCustomers(){
        shell("Customers");
        add(text("नया ग्राहक जोड़ें",18,true));
        EditText n=edit("Customer name",false),p=edit("Mobile number",false),a=edit("Address",false);
        Spinner sp=new Spinner(this);sp.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,plans));
        add(n);add(p);add(a);add(text("Monthly plan",14,true));add(sp);
        add(button("Save Customer",()->{
            if(n.getText().toString().trim().isEmpty()){msg("ग्राहक का नाम लिखें");return;}
            JSONObject o=new JSONObject();
            try{o.put("name",n.getText().toString().trim());o.put("phone",p.getText().toString().trim());
                o.put("address",a.getText().toString().trim());o.put("plan",sp.getSelectedItem().toString());
                o.put("active",true);customers.put(o);save();msg("ग्राहक सेव हो गया");showCustomers();
            }catch(Exception e){msg(e.getMessage());}
        }));
        add(text("ग्राहक सूची ("+customers.length()+")",18,true));
        for(int i=0;i<customers.length();i++){
            JSONObject o=customers.optJSONObject(i);
            if(o!=null)add(text((i+1)+". "+o.optString("name")+"  |  "+o.optString("plan")+"  |  "+o.optString("phone"),14,false));
        }
        nav();
    }
    String[] customerNames(){
        String[] a=new String[customers.length()];
        for(int i=0;i<a.length;i++)a[i]=customers.optJSONObject(i).optString("name");
        if(a.length==0)return new String[]{"No customers - add customer first"};
        return a;
    }
    int selectedCustomer(Spinner s){return Math.max(0,s.getSelectedItemPosition());}
    void showAttendance(){
        shell("Meal Absence");
        add(text("मासिक ग्राहक की अनुपस्थिति",18,true));
        if(customers.length()==0){add(text("पहले Customer List में ग्राहक जोड़ें।",15,false));nav();return;}
        customerSpinner=new Spinner(this);
        customerSpinner.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,customerNames()));
        EditText date=edit("Date (YYYY-MM-DD)",false);date.setText(today());
        CheckBox lunchAbsent=new CheckBox(this);lunchAbsent.setText("Lunch Absent — आज लंच नहीं दिया गया");
        CheckBox dinnerAbsent=new CheckBox(this);dinnerAbsent.setText("Dinner Absent — आज डिनर नहीं दिया गया");
        TextView planNote=text("",13,false);
        Runnable updatePlan=()->{
            JSONObject c=customers.optJSONObject(selectedCustomer(customerSpinner));
            String plan=c==null?"Lunch + Dinner":c.optString("plan","Lunch + Dinner");
            lunchAbsent.setVisibility(plan.equals("Dinner only")?View.GONE:View.VISIBLE);
            dinnerAbsent.setVisibility(plan.equals("Lunch only")?View.GONE:View.VISIBLE);
            planNote.setText("ग्राहक का प्लान: "+plan+"। केवल अनुपस्थित भोजन पर टिक करें। बिना टिक = भोजन दिया गया।");
            String key=date.getText().toString().trim()+"_"+selectedCustomer(customerSpinner);
            JSONObject saved=attendance.optJSONObject(key);
            lunchAbsent.setChecked(saved!=null&&saved.optBoolean("lunchAbsent",false));
            dinnerAbsent.setChecked(saved!=null&&saved.optBoolean("dinnerAbsent",false));
        };
        add(text("Customer",14,true));add(customerSpinner);add(date);add(planNote);
        add(lunchAbsent);add(dinnerAbsent);
        customerSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){updatePlan.run();}
        });
        date.addTextChangedListener(watch(updatePlan));
        updatePlan.run();
        add(button("Save Attendance",()->{
            String d=date.getText().toString().trim();if(d.isEmpty())d=today();
            String key=d+"_"+selectedCustomer(customerSpinner);
            JSONObject v=new JSONObject();
            try{
                JSONObject c=customers.optJSONObject(selectedCustomer(customerSpinner));
                String plan=c==null?"Lunch + Dinner":c.optString("plan","Lunch + Dinner");
                v.put("customer",customerSpinner.getSelectedItem().toString());
                v.put("lunchAbsent",!plan.equals("Dinner only")&&lunchAbsent.isChecked());
                v.put("dinnerAbsent",!plan.equals("Lunch only")&&dinnerAbsent.isChecked());
                attendance.put(key,v);save();msg("अनुपस्थिति सेव हो गई: "+d);
            }catch(Exception e){msg(e.getMessage());}
        }));
        add(text("टिक = अनुपस्थित / डिलीवरी नहीं हुई। बिना टिक = उपस्थित / डिलीवरी हुई। Lunch और Dinner अलग-अलग सेव होते हैं।",13,false));
        nav();
    }
    void showInvoice(){
        shell("Invoicing");
        add(text("Tiffin Service Invoice",19,true));
        if(customers.length()==0){add(text("पहले Customer List में ग्राहक जोड़ें।",15,false));nav();return;}
        Spinner customer=new Spinner(this);
        Spinner mealType=new Spinner(this);mealType.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,mealTypes));
        customer.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,customerNames()));
        Calendar cal=Calendar.getInstance();cal.set(Calendar.DAY_OF_MONTH,1);
        EditText from=edit("From date (YYYY-MM-DD)",false);
        from.setText(new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(cal.getTime()));
        EditText to=edit("To date (YYYY-MM-DD)",false);to.setText(today());
        EditText name=edit("Customer name",false),phone=edit("Mobile number",false),address=edit("Address",false);
        name.setText(customers.optJSONObject(0).optString("name"));
        phone.setText(customers.optJSONObject(0).optString("phone"));
        address.setText(customers.optJSONObject(0).optString("address"));
        customer.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> p){}
            public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){
                JSONObject c=customers.optJSONObject(pos);if(c!=null){name.setText(c.optString("name"));phone.setText(c.optString("phone"));address.setText(c.optString("address"));}
            }
        });
        EditText amount=edit("Invoice amount (₹) - attendance calculation",true),paid=edit("Amount received (₹)",true);
        TextView summary=text("पहले Calculate from Attendance दबाएँ।",14,true);
        TextView due=text("Balance due: ₹0.00",17,true);
        Runnable calcDue=()->due.setText(String.format(Locale.US,"Balance due: ₹%.2f",number(amount)-number(paid)));
        amount.addTextChangedListener(watch(calcDue));paid.addTextChangedListener(watch(calcDue));
        add(text("Customer",14,true));add(customer);add(text("Meal type",14,true));add(mealType);add(text("Billing period",14,true));add(from);add(to);
        add(name);add(phone);add(address);
        add(button("Calculate from Attendance",()->{
            try{
                JSONObject result=applyMealType(attendanceBill(selectedCustomer(customer),from.getText().toString().trim(),to.getText().toString().trim()),mealType.getSelectedItem().toString());
                amount.setText(String.format(Locale.US,"%.2f",result.optDouble("amount")));
                summary.setText("Plan: "+result.optString("plan")+"\nMeal type: "+result.optString("meal")+"\nLunch present: "+result.optInt("lunchCount")+
                    "  |  Dinner present: "+result.optInt("dinnerCount")+"\nकुल उपस्थित भोजन: "+result.optInt("mealCount")+
                    "\nप्रति भोजन दर: ₹"+String.format(Locale.US,"%.2f",result.optDouble("rate"))+
                    "\nअनुपस्थित भोजन का पैसा नहीं जोड़ा गया।");
                calcDue.run();
            }catch(Exception e){msg("Date YYYY-MM-DD में भरें। "+e.getMessage());}
        }));
        add(summary);add(amount);add(paid);add(due);
        add(button("Pay Now (UPI)",()->startUpiPayment(name.getText().toString(),Math.max(0,number(amount)-number(paid)), "BRT Tiffin Invoice")));
        add(button("Show Payment QR",()->showPaymentQr(Math.max(0,number(amount)-number(paid)))));
        add(button("Save Invoice + Generate PDF",()->{
            if(name.getText().toString().trim().isEmpty()||amount.getText().toString().trim().isEmpty()){msg("Customer name और amount भरें");return;}
            try{
                JSONObject calc=applyMealType(attendanceBill(selectedCustomer(customer),from.getText().toString().trim(),to.getText().toString().trim()),mealType.getSelectedItem().toString());
                JSONObject o=new JSONObject();
                o.put("name",name.getText().toString());o.put("phone",phone.getText().toString());o.put("address",address.getText().toString());
                o.put("meal",calc.optString("meal"));o.put("plan",calc.optString("plan"));o.put("from",from.getText().toString().trim());o.put("to",to.getText().toString().trim());
                o.put("lunchCount",calc.optInt("lunchCount"));o.put("dinnerCount",calc.optInt("dinnerCount"));o.put("mealCount",calc.optInt("mealCount"));
                o.put("rate",calc.optDouble("rate"));o.put("amount",number(amount));o.put("paid",number(paid));o.put("date",today());
                invoices.put(o);save();makePdf(o);msg("Attendance के अनुसार invoice सेव हो गया");
            }catch(Exception e){msg("पहले सही billing period भरें और Calculate from Attendance दबाएँ। "+e.getMessage());}
        }));
        add(text("Saved invoices: "+invoices.length(),14,false));
        nav();
    }
    JSONObject applyMealType(JSONObject result,String meal)throws Exception{
        int lunch=result.optInt("lunchCount"),dinner=result.optInt("dinnerCount");
        int count=meal.equals("Lunch")?lunch:(meal.equals("Dinner")?dinner:lunch+dinner);
        // The divisor belongs to the customer's subscribed monthly plan,
        // not to the one meal selected for this invoice.
        // A combined Lunch + Dinner subscription remains /60 even when
        // only lunch OR only dinner is being billed after an absence.
        boolean combinedPlan=result.optString("plan","Lunch + Dinner").equals("Lunch + Dinner");
        double rate=combinedPlan?3500.0/60.0:1700.0/30.0;
        result.put("meal",meal);result.put("mealCount",count);result.put("rate",rate);result.put("amount",count*rate);
        return result;
    }
    JSONObject attendanceBill(int customerIndex,String fromText,String toText)throws Exception{
        SimpleDateFormat fmt=new SimpleDateFormat("yyyy-MM-dd",Locale.US);fmt.setLenient(false);
        Calendar day=Calendar.getInstance();day.setTime(fmt.parse(fromText));
        Date end=fmt.parse(toText);if(day.getTime().after(end))throw new Exception("From date, To date से आगे नहीं हो सकती।");
        JSONObject customer=customers.optJSONObject(customerIndex);if(customer==null)throw new Exception("Customer नहीं मिला।");
        String plan=customer.optString("plan","Lunch + Dinner");
        int lunchCount=0,dinnerCount=0;
        while(!day.getTime().after(end)){
            String key=fmt.format(day.getTime())+"_"+customerIndex;
            JSONObject a=attendance.optJSONObject(key);
            if(a!=null){if(!a.optBoolean("lunchAbsent",false))lunchCount++;if(!a.optBoolean("dinnerAbsent",false))dinnerCount++;}else{if(!plan.equals("Dinner only"))lunchCount++;if(!plan.equals("Lunch only"))dinnerCount++;}
            day.add(Calendar.DAY_OF_MONTH,1);
        }
        int mealCount;double rate;
        if(plan.equals("Lunch only")){mealCount=lunchCount;rate=1700.0/30.0;}
        else if(plan.equals("Dinner only")){mealCount=dinnerCount;rate=1700.0/30.0;}
        else{mealCount=lunchCount+dinnerCount;rate=3500.0/60.0;}
        JSONObject result=new JSONObject();result.put("plan",plan);result.put("lunchCount",lunchCount);
        result.put("dinnerCount",dinnerCount);result.put("mealCount",mealCount);result.put("rate",rate);
        result.put("amount",mealCount*rate);return result;
    }
    android.text.TextWatcher watch(Runnable r){
        return new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){r.run();}
            public void afterTextChanged(android.text.Editable e){}};
    }
    double number(EditText e){try{return Double.parseDouble(e.getText().toString().trim());}catch(Exception x){return 0;}}
    void makePdf(JSONObject o){
        File f=null;
        try{
            com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(getApplicationContext());
            double due=Math.max(0,o.optDouble("amount")-o.optDouble("paid"));
            String upiUri=Uri.parse("upi://pay").buildUpon()
                .appendQueryParameter("pa",UPI_ID)
                .appendQueryParameter("pn",UPI_NAME)
                .appendQueryParameter("tn","BRT Invoice - "+o.optString("name"))
                .appendQueryParameter("am",String.format(Locale.US,"%.2f",due))
                .appendQueryParameter("cu","INR").build().toString();

            com.tom_roush.pdfbox.pdmodel.PDDocument doc=new com.tom_roush.pdfbox.pdmodel.PDDocument();
            com.tom_roush.pdfbox.pdmodel.PDPage page=new com.tom_roush.pdfbox.pdmodel.PDPage(
                new com.tom_roush.pdfbox.pdmodel.common.PDRectangle(595,842));
            doc.addPage(page);

            try(com.tom_roush.pdfbox.pdmodel.PDPageContentStream cs=
                    new com.tom_roush.pdfbox.pdmodel.PDPageContentStream(doc,page)){
                try{
                    Bitmap logo=BitmapFactory.decodeResource(getResources(),R.drawable.brt_logo);
                    if(logo!=null){
                        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
                        logo.compress(Bitmap.CompressFormat.PNG,100,bytes);
                        com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject img=
                            com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory.createFromImage(doc,logo);
                        float scale=Math.min(180f/logo.getWidth(),110f/logo.getHeight());
                        float w=logo.getWidth()*scale,h=logo.getHeight()*scale;
                        cs.drawImage(img,(595-w)/2,710,w,h);
                        logo.recycle();
                    }
                }catch(Exception ignored){}

                cs.beginText();
                cs.setFont(com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA_BOLD,23);
                cs.newLineAtOffset(40,680);cs.showText("B. R. TREATS");cs.endText();

                String[] lines={
                    "TIFFIN SERVICE INVOICE",
                    "Invoice date: "+o.optString("date"),
                    "Customer: "+o.optString("name"),
                    "Phone: "+o.optString("phone"),
                    "Address: "+o.optString("address"),
                    "Plan: "+o.optString("plan")+" | Meal type: "+o.optString("meal"),
                    "Billing period: "+o.optString("from")+" to "+o.optString("to"),
                    "Lunch present: "+o.optInt("lunchCount")+" | Dinner present: "+o.optInt("dinnerCount"),
                    "Total meals present: "+o.optInt("mealCount"),
                    String.format(Locale.US,"Rate per meal: Rs. %.2f",o.optDouble("rate")),
                    String.format(Locale.US,"Invoice amount: Rs. %.2f",o.optDouble("amount")),
                    String.format(Locale.US,"Received: Rs. %.2f",o.optDouble("paid")),
                    String.format(Locale.US,"Balance due: Rs. %.2f",due),
                    "Absent meals are not charged."
                };
                float y=640;
                for(int i=0;i<lines.length;i++){
                    cs.beginText();
                    cs.setFont(i==0?com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA_BOLD:
                        com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA,i==0?15:12);
                    cs.newLineAtOffset(40,y);cs.showText(lines[i]);cs.endText();
                    y-=29;
                }
                cs.beginText();
                cs.setFont(com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA,11);
                cs.newLineAtOffset(40,235);cs.showText("UPI ID: "+UPI_ID+" | Payee: "+UPI_NAME);cs.endText();
                cs.beginText();
                cs.setFont(com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA,10);
                cs.newLineAtOffset(40,215);cs.showText("Thank you for choosing B. R. Treats!");cs.endText();

                if(due>0.009){
                    // Draw a prominent payment button and make the whole area a PDF hyperlink.
                    cs.setNonStrokingColor(18,105,150);
                    cs.addRect(40,145,310,46);cs.fill();
                    cs.beginText();
                    cs.setNonStrokingColor(255,255,255);
                    cs.setFont(com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA_BOLD,17);
                    cs.newLineAtOffset(58,162);cs.showText("PAY NOW  -  TAP HERE TO PAY");cs.endText();

                    Bitmap qr=makeQr(upiUri,360,360);
                    com.tom_roush.pdfbox.pdmodel.graphics.image.PDImageXObject qrImg=
                        com.tom_roush.pdfbox.pdmodel.graphics.image.LosslessFactory.createFromImage(doc,qr);
                    cs.drawImage(qrImg,405,55,135,135);
                    qr.recycle();

                    com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink payLink=
                        new com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink();
                    payLink.setRectangle(new com.tom_roush.pdfbox.pdmodel.common.PDRectangle(35,140,320,56));
                    com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionURI payAction=
                        new com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionURI();
                    payAction.setURI(upiUri);payLink.setAction(payAction);page.getAnnotations().add(payLink);

                    com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink qrLink=
                        new com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink();
                    qrLink.setRectangle(new com.tom_roush.pdfbox.pdmodel.common.PDRectangle(400,50,145,145));
                    com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionURI qrAction=
                        new com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionURI();
                    qrAction.setURI(upiUri);qrLink.setAction(qrAction);page.getAnnotations().add(qrLink);

                    cs.beginText();
                    cs.setFont(com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA,9);
                    cs.newLineAtOffset(405,42);cs.showText("Scan QR or tap to pay");cs.endText();
                }else{
                    cs.beginText();
                    cs.setFont(com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA_BOLD,16);
                    cs.newLineAtOffset(40,165);cs.showText("PAID IN FULL - THANK YOU");cs.endText();
                }
            }

            f=new File(getExternalFilesDir(null),"BRT_Invoice_"+System.currentTimeMillis()+".pdf");
            doc.save(f);doc.close();

            final File invoiceFile=f;
            sharePdf(invoiceFile);
            PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
            pm.print("BRT Invoice",new PrintDocumentAdapter(){
                public void onLayout(PrintAttributes oldA,PrintAttributes newA,CancellationSignal cs,
                        LayoutResultCallback cb,Bundle ex){
                    cb.onLayoutFinished(new PrintDocumentInfo.Builder(invoiceFile.getName())
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).setPageCount(1).build(),true);
                }
                public void onWrite(PageRange[] pages,ParcelFileDescriptor dest,CancellationSignal cs,
                        WriteResultCallback cb){
                    try(InputStream in=new FileInputStream(invoiceFile);
                        OutputStream out=new FileOutputStream(dest.getFileDescriptor())){
                        byte[] buf=new byte[8192];int n;
                        while((n=in.read(buf))>0)out.write(buf,0,n);
                        cb.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                    }catch(Exception e){cb.onWriteFailed(e.toString());}
                }
            },null);
        }catch(Exception e){
            msg("PDF बनाने में समस्या: "+e.getMessage());
        }
    }
    void showManufacturing(){
        shell("Food Manufacturing");
        add(text("Garlic Peeling / Ginger Peeling",19,true));
        Spinner service=new Spinner(this);service.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Garlic Peeling","Ginger Peeling"}));
        EditText party=edit("Customer / Party name",false),qty=edit("Quantity (kg)",true),rate=edit("Rate per kg (₹)",true),received=edit("Amount received (₹)",true);
        TextView total=text("Total: ₹0.00",17,true);
        add(text("Service",14,true));add(service);add(party);add(qty);add(rate);add(received);add(total);
        Runnable calc=()->{double t=number(qty)*number(rate);total.setText(String.format(Locale.US,"Total: ₹%.2f   |   Balance: ₹%.2f",t,t-number(received)));};
        qty.addTextChangedListener(watch(calc));rate.addTextChangedListener(watch(calc));received.addTextChangedListener(watch(calc));
        add(button("Save Manufacturing Record",()->{
            if(party.getText().toString().trim().isEmpty()){msg("Party name भरें");return;}
            JSONObject o=new JSONObject();try{o.put("service",service.getSelectedItem().toString());o.put("party",party.getText().toString());
                o.put("quantity",number(qty));o.put("rate",number(rate));o.put("total",number(qty)*number(rate));o.put("received",number(received));o.put("date",today());
                manufacturing.put(o);save();msg("Manufacturing record सेव हो गया");showManufacturing();
            }catch(Exception e){msg(e.getMessage());}
        }));
        add(text("Saved records: "+manufacturing.length(),14,false));
        for(int i=manufacturing.length()-1;i>=0&&i>=manufacturing.length()-10;i--){
            JSONObject o=manufacturing.optJSONObject(i);if(o!=null)add(text(o.optString("date")+" | "+o.optString("service")+" | "+o.optString("party")+" | ₹"+o.optDouble("total"),13,false));
        }
        nav();
    }
    void sharePdf(File file){
        try{Uri uri=FileProvider.getUriForFile(this,"com.brtreats.businesspro.fileprovider",file);
            Intent share=new Intent(Intent.ACTION_SEND);share.setType("application/pdf");share.putExtra(Intent.EXTRA_STREAM,uri);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(Intent.createChooser(share,"Share BRT invoice PDF"));
        }catch(Exception e){msg("PDF share error: "+e.getMessage());}
    }
    Bitmap makeQr(String value,int width,int height)throws Exception{
        BitMatrix matrix=new MultiFormatWriter().encode(value,BarcodeFormat.QR_CODE,width,height);
        Bitmap bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
        for(int x=0;x<width;x++)for(int y=0;y<height;y++)bitmap.setPixel(x,y,matrix.get(x,y)?Color.BLACK:Color.WHITE);
        return bitmap;
    }
    void showPaymentQr(double amount){
        try{
            String uri="upi://pay?pa="+UPI_ID+"&pn="+Uri.encode(UPI_NAME)+"&am="+String.format(Locale.US,"%.2f",Math.max(0,amount))+"&cu=INR";
            ImageView image=new ImageView(this);image.setImageBitmap(makeQr(uri,700,700));image.setAdjustViewBounds(true);
            LinearLayout box=new LinearLayout(this);box.setPadding(dp(18),dp(12),dp(18),dp(12));box.setOrientation(1);
            TextView title=text("Scan to pay B. R. Treats",18,true);title.setGravity(Gravity.CENTER);box.addView(title);
            box.addView(image,new LinearLayout.LayoutParams(-1,dp(280)));
            image.setOnClickListener(v->startUpiPayment("B. R. Treats Invoice",Math.max(0,amount),"BRT Invoice Payment"));
            TextView hint=text("QR कोड पर टैप करें या स्कैन करें — UPI ऐप खुलेगा",13,true);hint.setTextColor(Color.rgb(20,130,85));hint.setGravity(Gravity.CENTER);box.addView(hint);
            TextView id=text("UPI ID: "+UPI_ID+"\nPayee: "+UPI_NAME+"\nAmount: ₹"+String.format(Locale.US,"%.2f",amount),14,false);id.setGravity(Gravity.CENTER);box.addView(id);
            new AlertDialog.Builder(this).setView(box).setPositiveButton("Pay Now", (dialog,which)->startUpiPayment("B. R. Treats Invoice",Math.max(0,amount),"BRT Invoice Payment")).setNegativeButton("Close",null).show();
        }catch(Exception e){msg("QR बनाने में समस्या: "+e.getMessage());}
    }
    void startUpiPayment(String customer,double amount,String note){
        if(amount<=0){msg("पहले सही बिल राशि भरें।");return;}
        try{
            Uri uri=Uri.parse("upi://pay").buildUpon().appendQueryParameter("pa",UPI_ID)
                .appendQueryParameter("pn",UPI_NAME).appendQueryParameter("tn",note+" - "+customer)
                .appendQueryParameter("am",String.format(Locale.US,"%.2f",amount)).appendQueryParameter("cu","INR").build();
            Intent intent=new Intent(Intent.ACTION_VIEW,uri);
            startActivity(Intent.createChooser(intent,"Pay with UPI app"));
        }catch(Exception e){msg("कोई UPI ऐप उपलब्ध नहीं मिला। "+e.getMessage());}
    }
    void msg(String s){new AlertDialog.Builder(this).setMessage(s).setPositiveButton("OK",null).show();}
}