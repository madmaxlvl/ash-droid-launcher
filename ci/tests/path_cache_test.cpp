#include "filesystem/pfd-path-cache.h"
#include "filesystem/pfd-path-stamps.h"
#include <fstream>
#include <unistd.h>
#include <sstream>
#include <iostream>
#include <stdexcept>
static int checks;
static void check(bool v,const char *s) { if(!v)throw std::runtime_error(s);++checks; }
static std::string encode(const pfdcache::Snapshot &s) { std::ostringstream o(std::ios::binary);check(pfdcache::write(o,s),"write");return o.str(); }
static bool decode(const std::string &bytes,const std::string &key,pfdcache::Snapshot &s) { std::istringstream i(bytes,std::ios::binary);return pfdcache::read(i,key,s); }
int main() {
 pfdcache::Snapshot s;s.key="/storage/9C33-6BBD/PokéFusionDS\nAPK-028";
 pfdcache::Stamp stamp;stamp.path="/storage/9C33-6BBD/PokéFusionDS";stamp.size=42;stamp.modified=123456789123;stamp.changed=234567891234;s.stamps.push_back(stamp);
 s.directories={"","Graphics","Graphics/Pokémon"};
 s.files={{"graphics/pokémon/fusion.png","Graphics/Pokémon/Fusion.PNG"}};
 std::string bytes=encode(s);pfdcache::Snapshot result;
 check(decode(bytes,s.key,result),"Unicode snapshot must round-trip");
 check(result.files==s.files && result.directories==s.directories && result.stamps[0].modified==s.stamps[0].modified,"round-trip metadata");
 check(!decode(bytes,"other-game",result),"cross-installation snapshot rejected");
 bool bounded=true;
 for(size_t n=0;n<bytes.size();++n) if(decode(bytes.substr(0,n),s.key,result)) bounded=false;
 check(bounded,"Every truncated prefix must fail");check(result.files==s.files,"Failure must not partially mutate destination");
 check(!decode(bytes+"x",s.key,result),"trailing bytes rejected");
 std::string corrupt=bytes;corrupt[0]='X';check(!decode(corrupt,s.key,result),"wrong magic");
 size_t count=10+4+s.key.size();corrupt=bytes;for(size_t i=0;i<4;++i)corrupt[count+i]=char(255);
 check(!decode(corrupt,s.key,result),"huge stamp count rejected before allocation");
 s.files[0].first="graphics/pokémon/wrong.png";check(!decode(encode(s),s.key,result),"mixed-case mapping mismatch rejected");
 for(const std::string &bad:std::vector<std::string>{"../Save.rxdata","/Save.rxdata","Graphics//bad","Graphics/../Save.rxdata","Graphics/./bad","Graphics/","a\\b",std::string("a\0b",3),std::string(4097,'x')})
   check(!pfdcache::relative(bad),"unsafe path");
 check(pfdcache::relative("Graphics/Pokémon/Fusion.PNG"),"safe Unicode path");
 std::vector<std::string> files;for(int i=0;i<250000;++i) files.push_back("sprite"+std::to_string(i)+".png");
 files.insert(files.end(),{"fusion.jpg","fusion.png","fusion2.png","fusion.preview.png","fusion"});std::sort(files.begin(),files.end());
 std::vector<std::string> tried;
 size_t visits=pfdcache::visitMatches(files,"fusion",[&](const std::string &name){tried.push_back(name);return name=="fusion.png";});
 check(visits==3 && tried==std::vector<std::string>({"fusion","fusion.jpg","fusion.png"}),"decoder fallback must stop on first accepted extension");
 tried.clear();pfdcache::visitMatches(files,"fusion",[&](const std::string &name){tried.push_back(name);return false;});
 check(tried.size()==4 && std::find(tried.begin(),tried.end(),"fusion2.png")==tried.end(),"prefix collision excluded");
 check(pfdcache::visitMatches(files,"absent",[](const std::string &){return true;})==0,"no unrelated sprite reads on miss");
 char temp[]="/tmp/pfd-index-XXXXXX";check(mkdtemp(temp)!=nullptr,"temporary real filesystem");
 std::string folder=temp,config=folder+"/mkxp.json",next=folder+"/mkxp.tmp",sprite=folder+"/Pokémon.PNG";
 { std::ofstream file(config);file<<"old config"; }
 pfdcache::Stamp original;check(pfdcache::fingerprint(folder,original),"real directory fingerprint");
 { std::ofstream file(next);file<<"new config"; }
 check(rename(next.c_str(),config.c_str())==0,"atomic replacement fixture");
 check(pfdcache::unchanged(original),"atomic config replacement must keep filename cache reusable");
 { std::ofstream file(sprite);file<<"new sprite"; }
 check(!pfdcache::unchanged(original),"new Unicode sprite invalidates filename metadata");
 pfdcache::Stamp added;check(pfdcache::fingerprint(folder,added),"updated directory fingerprint");
 check(rename(sprite.c_str(),(sprite+".renamed").c_str())==0,"rename fixture");
 check(!pfdcache::unchanged(added),"rename invalidates metadata");
 pfdcache::Stamp archive;check(pfdcache::fingerprint(config,archive),"mounted archive fingerprint");
 { std::ofstream file(config,std::ios::app);file<<"changed bundle"; }
 check(!pfdcache::unchanged(archive),"changed mounted archive invalidates cache");
 check(unlink((sprite+".renamed").c_str())==0 && unlink(config.c_str())==0 && rmdir(folder.c_str())==0,"fixture cleanup");
 check(!pfdcache::unchanged(original),"removed source invalidates cache");
 std::cout<<checks<<" native path-index assertions passed (250,000 unrelated filenames)\n";
}
