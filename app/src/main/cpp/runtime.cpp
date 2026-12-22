#include <jni.h>
#include <cstdint>
#include <string>
#include <dlfcn.h>
#include <vulkan/vulkan.h>

static std::string vulkanReport() {
    std::string report;
#if defined(__aarch64__)
    report += "Native CPU target: ARM64 (AArch64)\n";
#else
    report += "Native CPU target: not ARM64\n";
#endif
    void* loader = dlopen("libvulkan.so", RTLD_NOW | RTLD_LOCAL);
    if (!loader) { report += "\nVulkan loader: NOT FOUND"; return report; }
    auto getProc = reinterpret_cast<PFN_vkGetInstanceProcAddr>(dlsym(loader, "vkGetInstanceProcAddr"));
    if (!getProc) { report += "\nVulkan loader: ENTRY POINT MISSING"; dlclose(loader); return report; }
    auto createInstance = reinterpret_cast<PFN_vkCreateInstance>(getProc(VK_NULL_HANDLE, "vkCreateInstance"));
    if (!createInstance) { report += "\nVulkan: vkCreateInstance unavailable"; dlclose(loader); return report; }

    VkApplicationInfo appInfo{};
    appInfo.sType = VK_STRUCTURE_TYPE_APPLICATION_INFO;
    appInfo.pApplicationName = "GameHub";
    appInfo.applicationVersion = VK_MAKE_VERSION(0, 4, 0);
    appInfo.pEngineName = "GameHub Runtime";
    appInfo.engineVersion = VK_MAKE_VERSION(0, 1, 0);
    appInfo.apiVersion = VK_API_VERSION_1_0;
    VkInstanceCreateInfo createInfo{};
    createInfo.sType = VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO;
    createInfo.pApplicationInfo = &appInfo;

    VkInstance instance = VK_NULL_HANDLE;
    VkResult result = createInstance(&createInfo, nullptr, &instance);
    if (result != VK_SUCCESS) {
        report += "\nVulkan instance: FAILED (VkResult ";
        report += std::to_string(static_cast<int>(result)); report += ")";
        dlclose(loader); return report;
    }
    report += "\nVulkan instance: CREATED";
    auto enumerate = reinterpret_cast<PFN_vkEnumeratePhysicalDevices>(getProc(instance, "vkEnumeratePhysicalDevices"));
    auto getProperties = reinterpret_cast<PFN_vkGetPhysicalDeviceProperties>(getProc(instance, "vkGetPhysicalDeviceProperties"));
    auto destroyInstance = reinterpret_cast<PFN_vkDestroyInstance>(getProc(instance, "vkDestroyInstance"));
    if (enumerate && getProperties) {
        uint32_t count = 0;
        result = enumerate(instance, &count, nullptr);
        if (result == VK_SUCCESS && count > 0) {
            VkPhysicalDevice devices[8]{};
            uint32_t returned = count < 8 ? count : 8;
            result = enumerate(instance, &returned, devices);
            if (result == VK_SUCCESS && returned > 0) {
                VkPhysicalDeviceProperties props{};
                getProperties(devices[0], &props);
                report += "\nVulkan physical GPU: "; report += props.deviceName;
                report += "\nGPU API version: ";
                report += std::to_string(VK_VERSION_MAJOR(props.apiVersion)); report += ".";
                report += std::to_string(VK_VERSION_MINOR(props.apiVersion)); report += ".";
                report += std::to_string(VK_VERSION_PATCH(props.apiVersion));
            } else report += "\nPhysical GPU: QUERY FAILED";
        } else report += "\nPhysical GPU: NOT ENUMERATED";
    } else report += "\nPhysical GPU: QUERY FUNCTIONS MISSING";
    if (destroyInstance) destroyInstance(instance, nullptr);
    report += "\nVulkan instance: DESTROYED CLEANLY";
    dlclose(loader);
    return report;
}
extern "C" JNIEXPORT jstring JNICALL
Java_com_android3d_MainActivity_getRuntimeReport(JNIEnv* env, jclass) {
    std::string report = vulkanReport();
    return env->NewStringUTF(report.c_str());
}
