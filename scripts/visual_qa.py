#!/usr/bin/env python3
import sys,os,json
from PIL import Image
import numpy as np
api=sys.argv[1] if len(sys.argv)>1 else '34'; golden=f'qa/golden/android-{api}'; actual=f'qa/actual/api-{api}'; diff=f'qa/diff/api-{api}'; report='qa/report'; os.makedirs(diff,exist_ok=True);os.makedirs(report,exist_ok=True)
results=[]; threshold=.02
for name in ['home.png','analysis_tab.png','compression_tab.png']:
 g=os.path.join(golden,name);a=os.path.join(actual,name)
 if not os.path.exists(a): results.append({'name':name,'status':'missing_actual','diff_ratio':1.0});continue
 if not os.path.exists(g): results.append({'name':name,'status':'no_baseline','diff_ratio':None});continue
 x=np.asarray(Image.open(g).convert('RGB'),dtype=np.float32);y=np.asarray(Image.open(a).convert('RGB'),dtype=np.float32);h=min(x.shape[0],y.shape[0]);w=min(x.shape[1],y.shape[1]);d=float(np.abs(x[:h,:w]-y[:h,:w]).mean()/255.0);results.append({'name':name,'status':'pass' if d<=threshold else 'fail','diff_ratio':d})
json.dump({'api':api,'threshold':threshold,'results':results},open(os.path.join(report,f'visual_qa_{api}.json'),'w',encoding='utf-8'),ensure_ascii=False,indent=2)
print(json.dumps(results,ensure_ascii=False,indent=2));sys.exit(0 if all(r['status'] in ('pass','no_baseline') for r in results) else 1)
