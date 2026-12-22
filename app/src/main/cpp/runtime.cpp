#include <jni.h>
#include <cstdint>
#include <string>
#include <vulkan/vulkan.h>

static std::string vulkanReport() {
    std::string report;
#if defined(__aarch64__)
    report += "Native CPU target: ARM64 (AArch64)\n";
#else
    report += "Native CPU target: not ARM64\n";
#endif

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
    VkResult result = vkCreateInstance(&createInfo, nullptr, &instance);
    if (result != VK_SUCCESS) {
        report += "\nVulkan instance: FAILED (VkResult ";
        report += std::to_string(static_cast<int>(result));
        report += ")";
        return report;
    }

    report += "\nVulkan instance: CREATED";
    uint32_t count = 0;
    result = vkEnumeratePhysicalDevices(instance, &count, nullptr);
    if (result != VK_SUCCESS || count == 0) {
        report += "\nPhysical GPU: NOT ENUMERATED";
        vkDestroyInstance(instance, nullptr);
        return report;
    }

    VkPhysicalDevice devices[8]{};
    uint32_t returned = count < 8 ? count : 8;
    result = vkEnumeratePhysicalDevices(instance, &returned, devices);
    if (result == VK_SUCCESS && returned > 0) {
        VkPhysicalDeviceProperties properties{};
        vkGetPhysicalDeviceProperties(devices[0], &properties);
        report += "\nVulkan physical GPU: ";
        report += properties.deviceName;
        report += "\nGPU API version: ";
        report += std::to_string(VK_VERSION_MAJOR(properties.apiVersion));
        report += ".";
        report += std::to_string(VK_VERSION_MINOR(properties.apiVersion));
        report += ".";
        report += std::to_string(VK_VERSION_PATCH(properties.apiVersion));
    } else {
        report += "\nPhysical GPU: QUERY FAILED";
    }

    vkDestroyInstance(instance, nullptr);
    report += "\nVulkan instance: DESTROYED CLEANLY";
    return report;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_android3d_MainActivity_getRuntimeReport(JNIEnv* env, jclass) {
    std::string report = vulkanReport();
    return env->NewStringUTF(report.c_str());
}
