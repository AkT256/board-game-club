#!/usr/bin/env python3
"""Static checks; not a replacement for mvn test or a running application."""
import re, pathlib, xml.etree.ElementTree as ET, subprocess
from html.parser import HTMLParser
root = pathlib.Path(__file__).resolve().parents[1]
main = root / 'src/main'
views = main / 'resources/templates'
controllers = main / 'java/ru/fa/boardclub/web'
class Tags(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True); self.attrs=[]; self.forms=0
    def handle_starttag(self, tag, attrs):
        if tag == 'form':
            assert not self.forms, 'nested form'; self.forms += 1
        self.attrs.extend((tag,k,v) for k,v in attrs)
    def handle_endtag(self, tag):
        if tag == 'form': self.forms -= 1

def normalize(path): return re.sub(r'\{\w+\}', '{}', path)
route_set={('POST','/login'),('POST','/logout')}
for source in controllers.glob('*Controller.java'):
    data=source.read_text(encoding='utf-8')
    prefix=re.search(r'@RequestMapping\("([^"]+)"\)\s*public class',data)
    for method,path in re.findall(r'@(Get|Post)Mapping\("([^"]+)"\)',data):
        route_set.add((method.upper(),normalize((prefix[1] if prefix else '')+path)))
for path in views.glob('*.html'):
    content=path.read_text(encoding='utf-8'); p=Tags();p.feed(content);p.close();assert p.forms==0, path
    assert '<!DOCTYPE html>' in content, path
    for tag,k,v in p.attrs:
        if k=='th:replace':
            name=re.search(r'~\{([\w-]+)\s*::',v)[1]
            assert (views/(name+'.html')).exists(),(path,v)
        if k in ('th:href','th:action','th:src') and v.startswith('@{/'):
            route=v[2:-1].split('(')[0]
            if route.startswith('/webjars/'): continue
            if route.startswith('/css/') or route.startswith('/js/'):
                assert (main/'resources/static'/route.lstrip('/')).exists(),(path,route);continue
            method='POST' if k=='th:action' and ('POST',normalize(route)) in route_set else 'GET'
            assert (method,normalize(route)) in route_set,(path,route)
        assert k!='th:utext', ('unescaped text',path)
print(f'Templates/routes OK: {len(list(views.glob("*.html")))} templates, {len(route_set)} routes')
ET.parse(root/'pom.xml'); print('Maven POM XML OK')
subprocess.run(['java','scripts/ParseJava.java'],cwd=root,check=True)
