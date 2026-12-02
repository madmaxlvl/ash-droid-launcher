// Real production Bitmap/GL pixel tests. SDL font selection and engine lifetime
// services are fixtures; bitmap, shaders, texture pool and OpenGL are not mocked.
#include <SDL.h>
#include <SDL_ttf.h>
#include <cstdio>
#include <cstdlib>
#include <cstring>
#include <memory>
#include "bitmap.h"
#include "exception.h"
#include "font.h"
#include "graphics.h"
#include "config.h"
#include "eventthread.h"
#include "gl-fun.h"
#include "glstate.h"
#include "texpool.h"
#include "shader.h"
#include "global-ibo.h"
#include "quad.h"
#include "gl-meta.h"

extern "C" {
void *eglGetProcAddress(const char *);
unsigned int eglInitialize(void *, int *, int *);
unsigned int eglBindAPI(unsigned int);
unsigned int eglChooseConfig(void *, const int *, void **, int, int *);
void *eglCreatePbufferSurface(void *, void *, const int *);
void *eglCreateContext(void *, void *, void *, const int *);
unsigned int eglMakeCurrent(void *, void *, void *, void *);
void *SDL_GL_GetProcAddress(const char *name) { return eglGetProcAddress(name); }
}
static const char *fontPath;
static bool failFont=false;
Config::Config():defScreenW(256),defScreenH(256),solidFonts(false),subImageFix(false),textUploadFix(false),maxTextureSize(0){}
SyncPoint::Util::Util():mut(SDL_CreateMutex()),cond(SDL_CreateCond()){}
SyncPoint::Util::~Util(){SDL_DestroyCond(cond);SDL_DestroyMutex(mut);}

struct FontPrivate {
    TTF_Font *font;
    Color color{255,255,255,255}, outline{0,0,0,255};
};
Font::Font(const std::vector<std::string> *, int size):p(new FontPrivate) {
    p->font=TTF_OpenFont(fontPath,size ? size : 20);
    if(!p->font) { fprintf(stderr,"font: %s\n",TTF_GetError()); exit(2); }
}
Font::~Font(){ TTF_CloseFont(p->font); delete p; }
_TTF_Font *Font::getSdlFont(){if(failFont)throw Exception(Exception::SDLError,"fixture font failure");return p->font;}
Color &Font::getColor() const{return p->color;}
Color &Font::getOutColor() const{return p->outline;}
bool Font::getShadow() const{return false;}
bool Font::getOutline() const{return false;}
bool Font::getItalic() const{return false;}
Graphics::Graphics(RGSSThreadData *):p(nullptr){}
Graphics::~Graphics(){}
void Graphics::addDisposable(Disposable *){}
void Graphics::remDisposable(Disposable *){}
void Graphics::lock(bool){}
void Graphics::unlock(bool){}
struct SharedStatePrivate {
    Config conf{};
    RGSSThreadData data{nullptr,"pixel-test",nullptr,nullptr,60,1,conf,nullptr};
    std::unique_ptr<GLState> state;
    std::unique_ptr<GlobalIBO> ibo;
    std::unique_ptr<ShaderSet> shaders;
    std::unique_ptr<Quad> quad;
    std::unique_ptr<TexPool> pool;
    Graphics *graphics=nullptr;
    std::unique_ptr<Font> font;
    TEX::ID upload;
    TEXFBO scratch;
    int uploadW=128,uploadH=64;
    bool uploadDirty=false;
    void init() {
        conf.defScreenW=256; conf.defScreenH=256;
        state.reset(new GLState(conf));
        state->viewport.init(IntRect(0,0,256,256));
        ibo.reset(new GlobalIBO); ibo->ensureSize(1);
        pool.reset(new TexPool(16*1024*1024));
        shaders.reset(new ShaderSet);
        quad.reset(new Quad);
        graphics=new Graphics(&data);
        font.reset(new Font);
        upload=TEX::gen(); TEX::bind(upload); TEX::allocEmpty(uploadW,uploadH);
        TEXFBO::init(scratch); TEXFBO::allocEmpty(scratch,128,64); TEXFBO::linkFBO(scratch);
    }
    ~SharedStatePrivate() {
        font.reset(); delete graphics; quad.reset(); shaders.reset(); pool.reset();
        ibo.reset(); TEXFBO::fini(scratch); TEX::del(upload); state.reset();
    }
};
SharedState *SharedState::instance=nullptr;
int SharedState::rgssVersion=1;
SharedState::SharedState(RGSSThreadData *):p(new SharedStatePrivate){}
SharedState::~SharedState(){delete p;}
void SharedState::initInstance(RGSSThreadData *d){instance=new SharedState(d); instance->p->init();}
void SharedState::finiInstance(){delete instance;instance=nullptr;}
Config &SharedState::config()const{return p->conf;}
GLState &SharedState::_glState()const{return *p->state;}
GlobalIBO &SharedState::globalIBO(){return *p->ibo;}
void SharedState::ensureQuadIBO(size_t count){p->ibo->ensureSize(count);}
TexPool &SharedState::texPool()const{return *p->pool;}
ShaderSet &SharedState::shaders()const{return *p->shaders;}
Quad &SharedState::gpQuad()const{return *p->quad;}
Font &SharedState::defaultFont()const{return *p->font;}
Graphics &SharedState::graphics()const{return *p->graphics;}
RGSSThreadData &SharedState::rtData()const{return p->data;}
unsigned long long SharedState::runTime(){return SDL_GetTicks64()*1000;}
void SharedState::ensureTexSize(int w,int h,Vec2i &out){
    if(w>p->uploadW){p->uploadW=findNextPow2(w);p->uploadDirty=true;}
    if(h>p->uploadH){p->uploadH=findNextPow2(h);p->uploadDirty=true;}
    out=Vec2i(p->uploadW,p->uploadH);
}
void SharedState::bindTex(){TEX::bind(p->upload);if(p->uploadDirty){TEX::allocEmpty(p->uploadW,p->uploadH);p->uploadDirty=false;}}
TEXFBO &SharedState::gpTexFBO(int w,int h){
    if(w>p->scratch.width||h>p->scratch.height){
        p->scratch.width=std::max(p->scratch.width,findNextPow2(w));
        p->scratch.height=std::max(p->scratch.height,findNextPow2(h));
        TEX::bind(p->scratch.tex);TEX::allocEmpty(p->scratch.width,p->scratch.height);
    }return p->scratch;
}
static int passed=0,failed=0;
static void expect(bool ok,const char *name){printf("%s %s\n",ok?"PASS":"FAIL",name);ok?++passed:++failed;}
static bool pixel(Bitmap &b,int x,int y,int r,int g,int blue,int a){
    Color c=b.getPixel(x,y);
    return abs((int)c.red-r)<=2 && abs((int)c.green-g)<=2 && abs((int)c.blue-blue)<=2 && abs((int)c.alpha-a)<=2;
}
static void tests(){
    expect(Bitmap::checkRenderer(),"startup probe verifies clear, alpha and text on current backend");
    TEXFBO saved; TEXFBO::init(saved); TEXFBO::allocEmpty(saved,8,8); TEXFBO::linkFBO(saved); FBO::bind(saved.fbo);
    glState.scissorTest.set(true); glState.scissorBox.set(IntRect(1,1,3,3));
    failFont=true;bool threw=false;try{Bitmap::checkRenderer();}catch(const Exception &){threw=true;}failFont=false;
    GLint bound=0;gl.GetIntegerv(GL_FRAMEBUFFER_BINDING,&bound);
    expect(threw,"diagnostic probe propagates font failure");
    expect(bound==(GLint)saved.fbo.gl,"probe restores framebuffer after a font exception");
    expect(glState.scissorTest.get() && glState.scissorBox.get()==IntRect(1,1,3,3),"probe restores clipping after a font exception");
    glState.scissorTest.set(false);FBO::unbind();TEXFBO::fini(saved);
    Bitmap b(128,96); b.fillRect(0,0,128,96,Vec4(1,0,0,1)); b.clear();
    expect(pixel(b,100,70,0,0,0,0),"full clear removes old pixels");
    b.fillRect(0,0,128,96,Vec4(1,0,0,1));
    glState.scissorTest.set(true);glState.scissorBox.set(IntRect(0,0,8,8));
    b.clear();
    expect(pixel(b,100,70,0,0,0,0),"bitmap clear ignores inherited scene scissor");
    expect(glState.scissorTest.get() && glState.scissorBox.get()==IntRect(0,0,8,8),"bitmap clear restores scene clipping");
    glState.scissorTest.set(false);
    Bitmap src(128,96);src.fillRect(0,0,128,96,Vec4(1,0,0,0.5));
    b.fillRect(0,0,128,96,Vec4(0,0,1,1));
    b.fillRect(0,0,8,8,Vec4());
    b.blt(0,0,src,IntRect(0,0,128,96));
    expect(pixel(b,100,70,128,0,127,255),"partial transparent fill preserves other tainted regions for alpha blit");
    for(int mode=0;mode<2;++mode){
        shState->config().subImageFix=mode;
        for(int i=0;i<20;++i){
            b.clear(); b.drawText(IntRect(0,0,120,32),"MENU",Bitmap::Left);
            b.fillRect(0,(i%4)*16,4,12,Vec4(1,1,1,1));
            b.clear(); b.drawText(IntRect(0,48,90,32),"New",Bitmap::Left);
        }
        expect(pixel(b,2,2,0,0,0,0),mode?"compat texture path clears old cursor/text":"direct texture path clears old cursor/text");
    }
    b.fillRect(0,0,128,96,Vec4(0,0,1,1));
    b.clearRect(IntRect(8,8,-8,-8));
    b.blt(0,0,src,IntRect(0,0,128,96));
    expect(pixel(b,100,70,128,0,127,255),"negative-size clear_rect keeps untouched pixels marked");
    expect(pixel(b,2,2,255,0,0,128),"negative-size clear_rect clears its normalized rectangle");
    b.clear(); glState.scissorTest.set(true);glState.scissorBox.set(IntRect(0,0,8,8));
    b.blt(0,0,src,src.rect());
    expect(pixel(b,100,70,255,0,0,128),"blit ignores scene clip");
    Bitmap copy(b);
    expect(pixel(copy,100,70,255,0,0,128),"clone ignores scene clip");
    expect(glState.scissorTest.get(),"blit and clone restore scene clip");
    glState.scissorTest.set(false);
    const unsigned char rgba[]={255,0,0,255, 0,255,0,128, 0,0,255,255, 255,255,255,0};
    Bitmap raw((void *)rgba,2,2);
    expect(pixel(raw,1,0,0,255,0,128) && pixel(raw,0,1,0,0,255,255),"packed RGBA constructor initializes format before upload");
    bool rejected=false;try{Bitmap invalid(nullptr,2,2);}catch(const Exception &){rejected=true;}
    expect(rejected,"null pixel buffer is rejected");
    bool stable=true;
    for(int mode=0;mode<2;++mode){
        shState->config().subImageFix=false;
        shState->config().textUploadFix=mode;
        for(int selection=0;selection<6;++selection){
            Bitmap menu(128,96), baseline(128,96);
            // A viewport clip is deliberately active, as it can be during callbacks.
            glState.scissorTest.set(true);glState.scissorBox.set(IntRect(0,0,8,8));
            menu.drawText(IntRect(4,0,120,28),"OLD MENU");
            menu.fillRect(0,selection*12,3,8,Vec4(1,1,1,1));
            menu.clear(); menu.drawText(IntRect(8,48,110,24),"New");
            glState.scissorTest.set(false);
            baseline.drawText(IntRect(8,48,110,24),"New");
            std::vector<unsigned char> actual(128*96*4),expected(actual.size());
            menu.getRaw(actual.data(),actual.size()); baseline.getRaw(expected.data(),expected.size());
            stable &= actual==expected;
        }
    }
    expect(stable,"12 clipped menu redraws match clean pixel reference with both text paths");
    expect(gl.GetError()==GL_NO_ERROR,"render operations have no GL errors");
}
int main(int argc,char **argv){
    if(argc<2)return 2;fontPath=argv[1];
    auto getDisplay=reinterpret_cast<void *(*)(unsigned,void *,const int *)>(eglGetProcAddress("eglGetPlatformDisplayEXT"));
    void *display=getDisplay(0x31DD,nullptr,nullptr);int major=0,minor=0;
    if(!eglInitialize(display,&major,&minor)||!eglBindAPI(0x30A0))return 2;
    int attrs[]={0x3033,1,0x3040,0x40,0x3024,8,0x3023,8,0x3022,8,0x3021,8,0x3038};
    void *cfg=nullptr;int count=0;if(!eglChooseConfig(display,attrs,&cfg,1,&count)||!count)return 2;
    int sz[]={0x3057,256,0x3056,256,0x3038},ctxattrs[]={0x3098,3,0x3038};
    void *surface=eglCreatePbufferSurface(display,cfg,sz),*context=eglCreateContext(display,cfg,nullptr,ctxattrs);
    if(!eglMakeCurrent(display,surface,surface,context))return 2;
    SDL_Init(SDL_INIT_TIMER);TTF_Init();initGLFunctions();
    printf("Renderer: %s; %s\n",gl.GetString(GL_RENDERER),gl.GetString(GL_VERSION));
    try{SharedState::initInstance(nullptr);
        auto nativeBlit=gl.BlitFramebuffer;
        puts("Backend: native framebuffer blits"); tests();
        gl.BlitFramebuffer=nullptr;
        puts("Backend: shader copies (Thor compatibility)"); tests();
        gl.BlitFramebuffer=nativeBlit;
        SharedState::finiInstance();}
    catch(const Exception&e){fprintf(stderr,"native exception: %s\n",e.msg.c_str());return 2;}
    printf("Native bitmap pixels: %d passed, %d failed\n",passed,failed);
    TTF_Quit();SDL_Quit();return failed?1:0;
}
