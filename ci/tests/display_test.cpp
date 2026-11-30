#include "pfd-display.h"
#include <cassert>
#include <iostream>
int main() {
    auto a = pfdViewport(512,384,1920,1080,true);
    assert(a.x == 240 && a.y == 0 && a.width == 1440 && a.height == 1080);
    auto b = pfdViewport(640,480,1920,1080,false);
    assert(b.x == 0 && b.y == 0 && b.width == 1920 && b.height == 1080);
    auto c = pfdViewport(512,384,1080,1240,true);
    assert(c.x == 0 && c.y == 215 && c.width == 1080 && c.height == 810);
    auto d = pfdViewport(1024,768,1920,1080,true);
    assert(d.width == a.width && d.height == a.height); // game resize never shrinks physical output
    auto e = pfdViewport(512,384,1920,0,true);
    assert(e.width == 0 && e.height == 0);
    auto f = pfdViewport(512,384,800,600,true);
    assert(f.x == 0 && f.y == 0 && f.width == 800 && f.height == 600);
    std::cout << "6 native viewport regression cases passed\n";
}
