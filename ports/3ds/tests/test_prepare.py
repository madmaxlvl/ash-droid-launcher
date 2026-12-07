# SPDX-License-Identifier: GPL-2.0-or-later
"""Preparation safety and real converter integration, using our own synthetic game."""
from pathlib import Path
import hashlib,os,subprocess,sys,tempfile,unittest

PORT=Path(__file__).resolve().parents[1]
CONVERTER=Path(os.environ['PFD3DS_CONVERTER_ROOT']).resolve()

class PreparationTests(unittest.TestCase):
    def setUp(self):
        self.temp=tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root=Path(self.temp.name);self.game=self.root/'game';self.out=self.root/'sd'
        (self.game/'Data/Scripts').mkdir(parents=True)
        (self.game/'Graphics').mkdir()
        (self.game/'Game.ini').write_text('[Game]\nTitle=infinitefusion\nScripts=Data\\Scripts.rxdata\n')
        (self.game/'Data/Scripts/001_Settings.rb').write_text('module Settings\n SCREEN_WIDTH = 512\n SCREEN_HEIGHT = 384\nend\n')
        subprocess.run(['ruby','-rzlib','-e','File.binwrite(ARGV[0],Marshal.dump([[1,"Main",Zlib::Deflate.deflate("load_scripts_from_folder(\\\"Data/Scripts\\\")")]]))',str(self.game/'Data/Scripts.rxdata')],check=True)
        (self.game/'Game.exe').write_bytes(b'our synthetic excluded PC executable')
    def run_prepare(self,*extra):
        return subprocess.run([sys.executable,str(PORT/'prepare-game.py'),'--game',str(self.game),'--out',str(self.out),'--converter-root',str(CONVERTER),*extra],text=True,stdout=subprocess.PIPE,stderr=subprocess.STDOUT)
    def test_loose_scripts_are_inspected_and_original_is_unchanged(self):
        original={str(f.relative_to(self.game)):hashlib.sha256(f.read_bytes()).hexdigest() for f in self.game.rglob('*') if f.is_file()}
        result=self.run_prepare();self.assertEqual(result.returncode,0,result.stdout)
        self.assertIn('profile: infinite-fusion-loose',result.stdout)
        self.assertIn('screen: 512x384',result.stdout)
        self.assertIn('scripts: 2 sections',result.stdout)
        package=self.out/'rmxp3ds/games/pokefusion-kanto'
        self.assertTrue((package/'Data/Scripts/001_Settings.rb').is_file())
        self.assertFalse((package/'Game.exe').exists())
        self.assertIn('0.625000',(package/'mkxp.json').read_text())
        self.assertEqual(original,{str(f.relative_to(self.game)):hashlib.sha256(f.read_bytes()).hexdigest() for f in self.game.rglob('*') if f.is_file()})
    def test_dry_run_creates_no_package(self):
        result=self.run_prepare('--dry-run');self.assertEqual(result.returncode,0,result.stdout)
        self.assertFalse(self.out.exists())
    def test_overlapping_output_is_rejected(self):
        self.out=self.game
        result=self.run_prepare();self.assertNotEqual(result.returncode,0)
        self.assertFalse((self.game/'rmxp3ds').exists())
    def test_other_games_are_rejected_without_writing(self):
        (self.game/'Game.ini').write_text('[Game]\nTitle=Other game\n')
        result=self.run_prepare();self.assertNotEqual(result.returncode,0)
        self.assertFalse(self.out.exists())

if __name__=='__main__':unittest.main()
