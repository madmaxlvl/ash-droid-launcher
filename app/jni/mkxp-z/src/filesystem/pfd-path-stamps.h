#pragma once
#include "pfd-path-cache.h"
#include <sys/stat.h>
#ifndef _WIN32
#include <dirent.h>
#endif

namespace pfdcache {
// File contents are read live. Only directory entry names affect this index.
// Atomic config/save replacement changes directory timestamps without changing
// names: verify the names on that rare path instead of rebuilding every launch.
inline bool directoryNames(const std::string &path, uint64_t &hash) {
#ifdef _WIN32
    return false; // Persistent metadata is optional; retain live Windows indexing.
#else
    DIR *dir = opendir(path.c_str());
    if (!dir) return false;
    std::vector<std::string> names;
    while (dirent *entry = readdir(dir))
        if (std::string(entry->d_name) != "." && std::string(entry->d_name) != "..") names.emplace_back(entry->d_name);
    closedir(dir);
    std::sort(names.begin(), names.end());
    hash = 14695981039346656037ull;
    for (const auto &name : names) {
        for (unsigned char c : name) { hash ^= c; hash *= 1099511628211ull; }
        hash ^= 0; hash *= 1099511628211ull;
    }
    return true;
#endif
}
inline bool fingerprint(const std::string &path, Stamp &stamp, bool names = true) {
    struct stat st;
    if (::stat(path.c_str(), &st)) return false;
    stamp.path = path;
    stamp.size = S_ISDIR(st.st_mode) ? -1 : st.st_size;
    stamp.names = 0;
#if defined(__APPLE__)
    stamp.modified = int64_t(st.st_mtimespec.tv_sec) * 1000000000 + st.st_mtimespec.tv_nsec;
    stamp.changed = int64_t(st.st_ctimespec.tv_sec) * 1000000000 + st.st_ctimespec.tv_nsec;
#elif defined(__ANDROID__) || defined(__linux__)
    stamp.modified = int64_t(st.st_mtim.tv_sec) * 1000000000 + st.st_mtim.tv_nsec;
    stamp.changed = int64_t(st.st_ctim.tv_sec) * 1000000000 + st.st_ctim.tv_nsec;
#else
    stamp.modified = st.st_mtime; stamp.changed = st.st_ctime;
#endif
    return stamp.size != -1 || !names || directoryNames(path, stamp.names);
}
inline bool unchanged(const Stamp &saved) {
    Stamp now;
    if (!fingerprint(saved.path, now, false) || saved.size != now.size) return false;
    if (saved.modified == now.modified && saved.changed == now.changed) return true;
    if (saved.size != -1) return false;
    uint64_t names;
    return directoryNames(saved.path, names) && names == saved.names;
}
}
