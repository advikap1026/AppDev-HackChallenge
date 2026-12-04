"""End-to-end check of every API route.  Run:  python src/test_api.py
Uses its own housemaid_test.db, so your real data is untouched.
"""
import os
import sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
os.environ['HOUSEMAID_DB'] = 'housemaid_test.db'
import seed; seed.seed()
from app import app
c = app.test_client()
def call(method, path, token=None, **kw):
    h = {'Authorization': f'Bearer {token}'} if token else {}
    r = getattr(c, method)(path, headers=h, **kw)
    return r.status_code, r.get_json()
ok = lambda cond, msg: print(('PASS ' if cond else 'FAIL ') + msg) or (cond or sys.exit(1))

code, d = call('post', '/api/login/', json={'username':'cindy.y','password':'nope'}); ok(code==401, 'bad password rejected')
code, d = call('post', '/api/login/', json={'username':'cindy.y','password':'password'}); ok(code==200 and d['token'], 'login'); t=d['token']
code, d = call('get', '/api/items/'); ok(code==401, 'items need auth')
code, d = call('get', '/api/items/', t); ok(code==200 and len(d['items'])==8 and d['items'][0]['name']=='Whole Milk', 'list items sorted by expiry')
code, d = call('get', '/api/items/?expiring_within=3', t); ok(len(d['items'])==3, 'expiring filter')
code, d = call('post', '/api/items/', t, json={'name':'Tofu','location':'fridge','expiration_date':'2030-01-01','shared':True}); ok(code==201 and d['owner_name']=='Cindy Yang', 'create item'); tofu=d['id']
code, d = call('post', '/api/items/', t, json={'name':'X','location':'garage'}); ok(code==400, 'bad location rejected')
code, d = call('post', f'/api/items/{tofu}/', t, json={'name':'Silken Tofu','shared':False}); ok(d['name']=='Silken Tofu' and d['shared'] is False, 'update item')
code, d = call('get', f'/api/items/{tofu}/', t); ok(code==200, 'get one item')
items = call('get','/api/items/',t)[1]['items']; hummus=[i for i in items if i['name']=='Hummus'][0]['id']; milk=[i for i in items if i['name']=='Whole Milk'][0]['id']
code, d = call('post', f'/api/items/{hummus}/', t, json={'name':'mine now'}); ok(code==403, "can't edit roommate's item")
code, d = call('delete', f'/api/items/{hummus}/', t); ok(code==403, "can't delete roommate's private item")
code, d = call('delete', f'/api/items/{milk}/', t); ok(code==200, 'can clear out shared item')
code, d = call('delete', f'/api/items/{tofu}/', t); ok(code==200, 'delete own item')
code, d = call('get', '/api/households/me/', t); h=d['household']; ok(h['invite_code']=='A3D-123' and len(h['members'])==3 and len(h['join_requests'])==1, 'household details')
req = h['join_requests'][0]['id']
code, d = call('post', f'/api/households/requests/{req}/accept/', t); ok(len(d['household']['members'])==4 and not d['household']['join_requests'], 'accept join request')
code, d = call('post', '/api/register/', json={'name':'Lee','username':'lee','password':'pass1'}); ok(code==201, 'register'); lt=d['token']
code, d = call('post', '/api/register/', json={'name':'Lee','username':'lee','password':'pass1'}); ok(code==409, 'duplicate username')
code, d = call('get', '/api/items/', lt); ok(code==409, 'items need a household')
code, d = call('post', '/api/households/join/', lt, json={'invite_code':'a3d-123'}); ok(code==201 and d['status']=='requested', 'join by code makes request')
code, d = call('post', '/api/households/join/', lt, json={'invite_code':'ZZZ-999'}); ok(code==404, 'bad code')
reqid = call('get','/api/households/me/',t)[1]['household']['join_requests'][0]['id']
code, d = call('delete', f'/api/households/requests/{reqid}/', t); ok(not d['household']['join_requests'], 'decline request')
code, d = call('post', '/api/households/', lt, json={'name':'Lee Pad'}); ok(code==201 and len(d['household']['invite_code'])==7, 'create household')
code, d = call('post', '/api/users/me/', t, json={'name':'Cindy Y','notify_expiring':False}); ok(d['name']=='Cindy Y' and d['notify_expiring'] is False, 'update profile')
code, d = call('get', '/api/shopping/', t); ok(len(d['items'])==4 and d['items'][-1]['checked_by']['name']=='Maya Chen', 'shopping list')
code, d = call('post', '/api/shopping/', t, json={'name':'Rice','note':'Running low'}); ok(code==201 and d['note']=='Running low', 'add shopping'); sid=d['id']
code, d = call('post', f'/api/shopping/{sid}/', t, json={'checked':True}); ok(d['checked'] and d['checked_by']['username']=='cindy.y', 'check off')
code, d = call('post', '/api/shopping/', t, json={'name':'rice'}); ok(code==200 and d['id']==sid and not d['checked'], 'grabbed item re-added, no copy')
code, d = call('post', '/api/shopping/', t, json={'name':'RICE'}); ok(code==409, 'duplicate refused')
code, d = call('delete', f'/api/shopping/{sid}/', t); ok(code==200, 'remove shopping')
import base64 as _b64
png = _b64.b64encode(b'\x89PNG\r\n\x1a\n' + b'0'*20).decode()
code, d = call('post', '/api/items/', t, json={'name':'Photo Milk','photo_base64':png}); ok(code==201 and d['photo_url'].startswith('/uploads/'), 'create item with photo')
code2 = c.get(d['photo_url']).status_code; ok(code2==200, 'photo is served')
code, d = call('post', '/api/items/', t, json={'name':'Bad','photo_base64':'aGVsbG8='}); ok(code==400, 'non-image photo rejected')
code, d = call('get', '/api/households/preview/?invite_code=a3d-123', lt); ok(code==200 and d['household']['name']=='Elm St. House' and len(d['household']['members'])>=3, 'preview house by code')
code, d = call('get', '/api/households/preview/?invite_code=NOP-000', lt); ok(code==404, 'preview bad code')
code, d = call('post', '/api/users/me/', lt, json={'username':'cindy.y'}); ok(code==409, 'username taken')
code, d = call('post', '/api/users/me/', lt, json={'username':'@LeeK','email':'lee@example.com','password':'newpass'}); ok(d['username']=='leek' and d['email']=='lee@example.com', 'update username + email')
code, d = call('post', '/api/login/', json={'username':'leek','password':'newpass'}); ok(code==200, 'login with new password'); lt=d['token']
code, d = call('post', '/api/users/me/', lt, json={'email':'not-an-email'}); ok(code==400, 'bad email rejected')
code, d = call('post', '/api/households/leave/', t); ok(d['household'] is None, 'leave house')
code, d = call('post', '/api/logout/', t); code, d = call('get','/api/users/me/', t); ok(code==401, 'logout invalidates token')
print('ALL PASSED')
