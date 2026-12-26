#include <stdbool.h>
#include <logwrap/logwrap.h>

extern "C" int android_fork_execvp_ext(int argc, const char* const* argv, int* status,
                                       bool ignore_int_quit, int log_target, bool abbreviated,
                                       const char* file_path, void* opts __unused,
                                       int opts_len __unused) {
    return logwrap_fork_execvp(argc, argv, status, ignore_int_quit, log_target, abbreviated,
                               file_path);
}
