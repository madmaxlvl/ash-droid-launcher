#pragma once

// Bounded, versioned filename metadata. No game data, Ruby or executable code is
// stored here. The caller validates source fingerprints before using a snapshot.
#include <cstdint>
#include <algorithm>
#include <istream>
#include <ostream>
#include <string>
#include <vector>
#include <utility>

namespace pfdcache {
const uint32_t maxFiles = 2000000, maxDirectories = 100000, maxStamps = 300000;
const uint64_t maxBytes = 256ull * 1024 * 1024;
// Exact name or extension variants only; never visit an unrelated filename.
template<class Visitor>
size_t visitMatches(const std::vector<std::string> &files, const std::string &name, Visitor visit) {
    size_t count = 0;
    for (auto i = std::lower_bound(files.begin(), files.end(), name); i != files.end() && i->compare(0, name.size(), name) == 0; ++i) {
        if (i->size() != name.size() && (*i)[name.size()] != '.') continue;
        ++count;
        if (visit(*i)) break;
    }
    return count;
}
struct Stamp {
    std::string path;
    int64_t size, modified, changed;
    uint64_t names = 0;
};
struct Snapshot {
    std::string key;
    std::vector<Stamp> stamps;
    std::vector<std::string> directories;
    std::vector<std::pair<std::string, std::string>> files;
};
inline bool relative(const std::string &s, bool root = false) {
    if (s.empty()) return root;
    if (s.size() > 4096 || s[0] == '/' || s.find('\0') != std::string::npos || s.find('\\') != std::string::npos) return false;
    size_t begin = 0;
    do {
        size_t end = s.find('/', begin);
        std::string part = s.substr(begin, end == std::string::npos ? end : end - begin);
        if (part.empty() || part == "." || part == "..") return false;
        if (end == std::string::npos) break;
        begin = end + 1;
    } while (begin <= s.size());
    return true;
}
class Reader {
    std::istream &in;
    uint64_t remaining = maxBytes;
public:
    explicit Reader(std::istream &in) : in(in) {}
    bool bytes(char *p, size_t n) {
        if (n > remaining) return false;
        remaining -= n;
        return bool(in.read(p, n));
    }
    bool number(uint64_t &v, unsigned n = 4) {
        unsigned char b[8];
        if (!bytes(reinterpret_cast<char *>(b), n)) return false;
        v = 0;
        for (unsigned i = 0; i < n; ++i) v |= uint64_t(b[i]) << (8 * i);
        return true;
    }
    bool text(std::string &s, size_t max = 4096) {
        uint64_t length;
        if (!number(length) || length > max || length > remaining) return false;
        s.resize(length);
        return !length || bytes(&s[0], length);
    }
};
class Writer {
    std::ostream &out;
    uint64_t remaining = maxBytes;
public:
    explicit Writer(std::ostream &out) : out(out) {}
    bool bytes(const char *p, size_t n) {
        if (n > remaining) return false;
        remaining -= n;
        return bool(out.write(p, n));
    }
    bool number(uint64_t v, unsigned n = 4) {
        char b[8];
        for (unsigned i = 0; i < n; ++i) b[i] = char((v >> (8 * i)) & 255);
        return bytes(b, n);
    }
    bool text(const std::string &s, size_t max = 4096) {
        return s.size() <= max && number(s.size()) && bytes(s.data(), s.size());
    }
};
inline bool write(std::ostream &out, const Snapshot &s) {
    if (s.files.size() > maxFiles || s.directories.size() > maxDirectories || s.stamps.size() > maxStamps) return false;
    Writer w(out);
    if (!w.bytes("PFDPATH028", 10) || !w.text(s.key, 65536) || !w.number(s.stamps.size())) return false;
    for (const auto &stamp : s.stamps)
        if (!w.text(stamp.path, 8192) || !w.number(uint64_t(stamp.size), 8) || !w.number(uint64_t(stamp.modified), 8) || !w.number(uint64_t(stamp.changed), 8) || !w.number(stamp.names, 8)) return false;
    if (!w.number(s.directories.size())) return false;
    for (const auto &dir : s.directories)
        if (!relative(dir, true) || !w.text(dir)) return false;
    if (!w.number(s.files.size())) return false;
    for (const auto &file : s.files)
        if (!relative(file.first) || !relative(file.second) || !w.text(file.first) || !w.text(file.second)) return false;
    return bool(out);
}
inline bool read(std::istream &in, const std::string &key, Snapshot &result) {
    Snapshot s;
    Reader r(in);
    char magic[10]; uint64_t count;
    if (!r.bytes(magic, 10) || std::string(magic, 10) != "PFDPATH028" || !r.text(s.key, 65536) || s.key != key || !r.number(count) || count > maxStamps) return false;
    for (uint64_t i = 0; i < count; ++i) {
        Stamp stamp; uint64_t a, b, c;
        if (!r.text(stamp.path, 8192) || stamp.path.empty() || stamp.path.find('\0') != std::string::npos || !r.number(a, 8) || !r.number(b, 8) || !r.number(c, 8) || !r.number(stamp.names, 8)) return false;
        stamp.size = int64_t(a); stamp.modified = int64_t(b); stamp.changed = int64_t(c);
        s.stamps.push_back(std::move(stamp));
    }
    if (!r.number(count) || count > maxDirectories) return false;
    for (uint64_t i = 0; i < count; ++i) {
        std::string dir;
        if (!r.text(dir) || !relative(dir, true)) return false;
        s.directories.push_back(std::move(dir));
    }
    if (!r.number(count) || count > maxFiles) return false;
    for (uint64_t i = 0; i < count; ++i) {
        std::string lower, mixed;
        if (!r.text(lower) || !r.text(mixed) || !relative(lower) || !relative(mixed)) return false;
        std::string expected = mixed;
        for (char &c : expected) if (c >= 'A' && c <= 'Z') c += 'a' - 'A';
        if (lower != expected) return false;
        s.files.emplace_back(std::move(lower), std::move(mixed));
    }
    if (in.peek() != std::char_traits<char>::eof()) return false;
    result = std::move(s);
    return true;
}
}
