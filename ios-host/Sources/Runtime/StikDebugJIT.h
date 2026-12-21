#pragma once
#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

/// Returns true if the current iOS process already has CS_DEBUGGED (JIT enabled via StikDebug/TrollStore).
bool fcl_ios_is_jit_enabled(void);

/// Checks available memory limit (bytes) via os_proc_available_memory().
size_t fcl_ios_available_memory_bytes(void);

/// Attempts to prepare a dual-mapped RW/RX region (vm_remap) for JIT/CodeCache if needed on TXM devices.
/// Returns true if JIT execution is ready.
bool fcl_ios_prepare_jit_substrate(void);

#ifdef __cplusplus
}
#endif
