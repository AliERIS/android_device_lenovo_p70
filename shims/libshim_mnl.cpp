#include <dlfcn.h>
#include <errno.h>
#include <pthread.h>
#include <stdint.h>

extern "C" int pthread_mutex_destroy(pthread_mutex_t* mutex) {
    // MTK's legacy libmnl.so calls pthread_mutex_destroy twice during shutdown;
    // return EBUSY like pre-API-28 Bionic instead of triggering FORTIFY SIGABRT.
    if (mutex != nullptr && reinterpret_cast<const volatile uint16_t*>(mutex)[0] == 0xffff) {
        return EBUSY;
    }
    using destroy_fn = int (*)(pthread_mutex_t*);
    static destroy_fn real_destroy =
        reinterpret_cast<destroy_fn>(dlsym(RTLD_NEXT, "pthread_mutex_destroy"));
    return real_destroy != nullptr ? real_destroy(mutex) : EINVAL;
}
