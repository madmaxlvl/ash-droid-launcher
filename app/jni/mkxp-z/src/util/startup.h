#pragma once
#include "debugwriter.h"

#ifdef __ANDROID__
#include <cstdio>
#include <cstdlib>
#include <time.h>
#endif

// Journal each initialization boundary before a native crash can terminate the process.
inline void startupStage(const char *message) {
    Debug() << "PFD024:" << message;
#ifdef __ANDROID__
    const char *path = std::getenv("PFD_SESSION_LOG");
    if (!path) return;
    FILE *out = std::fopen(path, "a");
    if (!out) return;
    timespec now{};
    clock_gettime(CLOCK_BOOTTIME, &now);
    std::fprintf(out, "%lld PFD024: %s\n",
                 static_cast<long long>(now.tv_sec) * 1000 + now.tv_nsec / 1000000, message);
    std::fclose(out);
#endif
}
