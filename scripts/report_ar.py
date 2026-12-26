#!/usr/bin/env python3
import sys,json
api=sys.argv[1] if len(sys.argv)>1 else '34';data=json.load(open(f'qa/report/visual_qa_{api}.json',encoding='utf-8'));rows=data['results'];failed=[r for r in rows if r['status']=='fail'];ratio=len(failed)/len(rows)*100 if rows else 0
lines=[f'# تقرير الفحص البصري — Android API {api}','',f'- اللقطات المفحوصة: {len(rows)}',f'- الناجحة أو بلا baseline: {len(rows)-len(failed)}',f'- الفاشلة: {len(failed)}',f'- نسبة الأخطاء: {ratio:.2f}%','']
if failed:
 lines+=['## تفاصيل النقص']+[f"- {r['name']}: فرق {r['diff_ratio']*100:.2f}% (العتبة 2%)" for r in failed]
else: lines+=['## النتيجة: لا أخطاء بصرية فوق العتبة']
out=f'qa/report/report_ar_{api}.md';open(out,'w',encoding='utf-8').write('\n'.join(lines));print('\n'.join(lines))
