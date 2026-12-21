#include "StikDebugJIT.h"

#include <mach/mach.h>
#include <mach/vm_map.h>
#include <os/proc.h>
#include <stdio.h>
#include <sys/types.h>
#include <unistd.h>

#define CS_OPS_STATUS 0
#define CS_DEBUGGED   0x10000000

extern int csops(pid_t pid, unsigned int ops, void *useraddr, size_t usersize);

bool fcl_ios_is_jit_enabled(void) {
    uint32_t flags = 0;
    if (csops(getpid(), CS_OPS_STATUS, &flags, sizeof(flags)) != 0) {
        return false;
    }
    return (flags & CS_DEBUGGED) != 0;
}

size_t fcl_ios_available_memory_bytes(void) {
#if defined(__APPLE__)
    return os_proc_available_memory();
#else
    return 0;
#endif
}

bool fcl_ios_prepare_jit_substrate(void) {
    if (fcl_ios_is_jit_enabled()) {
        printf("[StikDebugJIT] CS_DEBUGGED active. Available memory: %zu MB\n",
               fcl_ios_available_memory_bytes() / (1024 * 1024));
        return true;
    }
    printf("[StikDebugJIT] CS_DEBUGGED not active. Please attach StikDebug before launching MC.\n");
    return false;
}
