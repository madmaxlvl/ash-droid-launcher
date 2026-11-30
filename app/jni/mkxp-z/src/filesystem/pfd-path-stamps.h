#pragma once
#include "pfd-path-cache.h"
#include <sys/stat.h>
#include <cerrno>
#include <memory>
#ifndef _WIN32
#include <dirent.h>
#endif

namespace pfdcache {
// File contents are read live. Only directory entry names affect this index.
// Atomic config/save replacement changes directory timestamps without changing
// names. FAT and some host filesystems also coalesce timestamps. Validate names
// directly (without statting every file) instead of trusting timestamp precision.
inline bool directoryNames(const std::string &path, uint64_t &hash) {
#ifdef _WIN32
    return false; // Persistent metadata is optional; retain live Windows indexing.
#else
    std::unique_ptr<DIR, decltype(&closedir)> dir(opendir(path.c_str()), closedir);
    if (!dir) return false;
    std::vector<std::pair<std::string, unsigned char>> names;
    for (;;) {
        errno = 0;
        dirent *entry = readdir(dir.get());
        if (!entry) { if (errno) return false; break; }
        if (std::string(entry->d_name) != "." && std::string(entry->d_name) != "..")
            names.emplace_back(entry->d_name, entry->d_type);
    }
    std::sort(names.begin(), names.end());
    hash = 14695981039346656037ull;
    for (const auto &name : names) {
        for (unsigned char c : name.first) { hash ^= c; hash *= 1099511628211ull; }
        hash ^= 0; hash *= 1099511628211ull;
        hash ^= name.second; hash *= 1099511628211ull;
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
    if (saved.size != -1) return saved.modified == now.modified && saved.changed == now.changed;
    uint64_t names;
    return directoryNames(saved.path, names) && names == saved.names;
}
}
