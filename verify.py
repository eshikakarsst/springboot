"""Run after mvn package. Uses only Python 3 standard library and an isolated H2 database."""
import json
import subprocess
import tempfile
import time
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.error import HTTPError, URLError
from contextlib import contextmanager

jar = Path('target/campus-equipment-lending-1.0.jar').resolve()
base = 'http://localhost:18082/api/'

@contextmanager
def server(folder):
    process = subprocess.Popen(['java', '-jar', str(jar), '--server.port=18082',
                                '--server.address=127.0.0.1'], cwd=folder)
    try:
        for _ in range(90):
            if process.poll() is not None:
                raise RuntimeError('Spring Boot failed to start')
            try:
                urlopen(base+'profiles', timeout=3).close()
                break
            except URLError:
                time.sleep(1)
        else:
            raise RuntimeError('Startup timed out')
        yield
    finally:
        process.terminate()
        process.wait(timeout=30)


def check(method, path, status=200, body=None):
    data = None if body is None else json.dumps(body).encode()
    req = Request(base+path, data, {'Content-Type': 'application/json'}, method=method)
    try:
        response = urlopen(req, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        result = response.read()
        assert response.status == status, (path, response.status, result)
        print('PASS', method, path, status, flush=True)
        if status < 400:
            return json.loads(result)


profile = dict(name='Media Lab Lending Desk', email='media-desk@example.test',
               summary='Camera and audio equipment', tags=['media'])
listing = dict(name='Camera CAM-014', description='Mirrorless camera kit with battery and bag',
               tags=['camera'], ownerId=1)
with tempfile.TemporaryDirectory() as folder:
    with server(folder):
        assert check('GET', 'profiles')['content'] == []
        check('GET', 'not-a-real-route', 404)
        assert check('POST', 'profiles', 201, profile) == dict(profile, id=1)
        assert check('GET', 'listings/by-owner/1')['content'] == []
        assert check('POST', 'listings', 201, listing) == dict(listing, id=1)
        assert check('GET', 'listings/by-owner/1')['content'] == [dict(listing, id=1)]
        check('POST', 'profiles', 409, dict(profile, email=profile['email'].upper()))
        check('POST', 'profiles', 400, dict(profile, email='invalid'))
        check('POST', 'listings', 404, dict(listing, ownerId=99))
        check('GET', 'listings/by-owner/99', 404)
        for path, record, tag in [('profiles', profile, 'MeDiA'), ('listings', listing, 'CaMeRa')]:
            one = path+'/1'
            expected = dict(record, id=1)
            assert check('GET', path)['content'] == [expected]
            assert check('GET', one) == expected
            assert check('GET', path+'/search?tag='+tag)['content'] == [expected]
            assert check('GET', path+'/search?tag='+tag[:3])['content'] == []
            check('GET', path+'/99', 404)
            check('PUT', one, 400, {'name':'Incomplete'})
            check('PATCH', one, 400, {'name':' '})
            check('PATCH', one, 400, {'tags':None})
            updated = dict(record, name='Replacement', tags=['new'])
            assert check('PUT', one, 200, updated) == dict(updated, id=1)
            assert check('PATCH', one, 200, {'name':'Edited'}) == dict(updated, name='Edited', id=1)
            assert check('PUT', one, 200, record) == expected
    with server(folder):
        assert check('GET', 'profiles/1') == dict(profile, id=1)
        assert check('GET', 'listings/1') == dict(listing, id=1)
        assert check('GET', 'listings/by-owner/1')['content'] == [dict(listing, id=1)]
print('PASS restart and persistence')
