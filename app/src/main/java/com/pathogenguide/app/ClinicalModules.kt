package com.pathogenguide.app

import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.InputType
import java.util.Locale

/** Builds the Tools tab: scores/calculations, dose/infusion and procedures. */
internal fun MainActivity.buildClinicalModules(): View {
 hideKeyboard()
 val shell=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(bg())}
 val header=LinearLayout(this).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(16),dp(14),dp(12),dp(10))}
 val title=TextView(this).apply{text="Clinical decision support";textSize=ts(19f);setTypeface(typeface,Typeface.BOLD);setTextColor(fg())}
 header.addView(title,LinearLayout.LayoutParams(0,-2,1f));shell.addView(header)
 val tabGrid=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),dp(6),dp(12),dp(8))}
 shell.addView(tabGrid)
 val scroll=ScrollView(this);val body=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(16),dp(10),dp(16),dp(24))};scroll.addView(body);shell.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
 fun textCard(head:String,sub:String,details:String){val c=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;background=rounded(cardBg(),lineColor(),14);setPadding(dp(13),dp(12),dp(13),dp(13))};c.addView(TextView(this).apply{text=head;textSize=ts(15f);setTypeface(typeface,Typeface.BOLD);setTextColor(fg())});c.addView(TextView(this).apply{text=sub;textSize=ts(11f);setTextColor(primary());setPadding(0,dp(3),0,dp(5))});c.addView(TextView(this).apply{text=details;textSize=ts(12f);setTextColor(fg());setTextIsSelectable(true)});body.addView(c,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(10)})}
 var tabRow:LinearLayout?=null
 var tabCount=0
 val tabButtons=ArrayList<View>()
 fun tab(label:String,action:()->Unit){
  if(tabCount%3==0){tabRow=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL};tabGrid.addView(tabRow,LinearLayout.LayoutParams(-1,dp(42)).apply{bottomMargin=dp(5)})}
  val idx=tabCount
  val btn=textButton(label){tabButtons.forEachIndexed{i,v->v.alpha=if(i==idx)1f else 0.55f};action()}
  tabButtons.add(btn)
  tabRow!!.addView(btn,LinearLayout.LayoutParams(0,-1,1f).apply{if(tabCount%3!=0)marginStart=dp(6)})
  tabCount++
 }
 fun showScores(group:String?=null,query:String=""){body.removeAllViews();fillScores(body,group,query){g,q->showScores(g,q)}}
 fun showCalculators(category:String?=null,query:String=""){body.removeAllViews();fillCalculators(body,category,query){c,q->showCalculators(c,q)}}
 fun showDose(){body.removeAllViews();fillDoseTool(body)}
 fun showInfusion(){body.removeAllViews();fillInfusionTool(body)}
 fun showProcedures(){body.removeAllViews();body.addView(TextView(this).apply{text="Procedure preparation and safety checklists";textSize=ts(13f);setTextColor(muted());setPadding(0,0,0,dp(10))});
  textCard("Vascular access","Peripheral IV / IO preparation","Confirm indication, patient identity, allergies, site and equipment. Use aseptic non-touch technique. Select an appropriate device and site, secure and label access, document attempts and reassess for infiltration, extravasation or infection. Intraosseous access is for emergency use when indicated and requires training and local protocol.")
  textCard("Lumbar puncture","Pre-procedure safety","Confirm indication and consent; assess contraindications including cardiorespiratory instability, local infection and features requiring neuroimaging before LP. Review bleeding risk/anticoagulants. Record baseline neurology, use aseptic technique, collect correctly labelled tubes and monitor after the procedure. Follow age-specific and local protocols.")
  textCard("Pleural aspiration / chest drain","Preparation and monitoring","Confirm side and indication with imaging/ultrasound where appropriate, consent, coagulation/anticoagulant review and monitoring. Use trained operators, sterile technique and local procedural guidance. Reassess symptoms, observations and imaging as indicated; recognise bleeding, organ injury, infection and re-expansion pulmonary oedema.")
  textCard("Blood transfusion","Bedside safety","Verify prescription, consent, patient identity, compatibility documentation and product details with the required independent check. Record baseline observations, monitor according to policy and stop transfusion immediately if a reaction is suspected; maintain IV access and follow the transfusion reaction protocol.")
 }
 tab("Scores"){showScores()};tab("Calculators"){showCalculators()};tab("Dose"){showDose()};tab("Infusion"){showInfusion()};tab("Procedures"){showProcedures()}
 tabButtons.forEachIndexed{i,v->v.alpha=if(i==0)1f else 0.55f}
 showScores()
 return shell
}
