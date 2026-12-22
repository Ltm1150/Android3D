#include <jni.h>
#include <cstdint>
#include <string>
#include <dlfcn.h>
#include <vulkan/vulkan.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_android3d_MainActivity_getRuntimeReport(JNIEnv* env, jclass) {
#if defined(__aarch64__)
    const char* abi = "ARM64 (AArch64)";
#elif defined(__arm__)
    const char* abi = "ARM32";
#elif defined(__x86_64__)
    const char* abi = "x86-64";
#else
    const char* abi = "Unknown";
#endif

    std::string report;
    report += "Native CPU target: ";
    report += abi;
    report += "\n\n";

    void* vulkan = dlopen("libvulkan.so", RTLD_NOW | RTLD_LOCAL);
    if (vulkan) {
        report += "Vulkan loader: FOUND\n";
        using EnumerateVersion = int (*)(uint32_t*);
        auto enumerateVersion = reinterpret_cast<EnumerateVersion>(
            dlsym(vulkan, "vkEnumerateInstanceVersion"));
        if (enumerateVersion) {
            uint32_t version = 0;
            if (enumerateVersion(&version) == 0) {
                report += "Vulkan API: ";
                report += std::to_string(VK_VERSION_MAJOR(version));
                report += ".";
                report += std::to_string(VK_VERSION_MINOR(version));
                report += ".";
                report += std::to_string(VK_VERSION_PATCH(version));
            } else {
                report += "Vulkan API: version query failed";
            }
        } else {
            report += "Vulkan API: 1.0 entry point";
        }
        dlclose(vulkan);
    } else {
        report += "Vulkan loader: NOT FOUND";
    }

    report += "\n\nNative bridge: LOADED";
    return env->NewStringUTF(report.c_str());
}
