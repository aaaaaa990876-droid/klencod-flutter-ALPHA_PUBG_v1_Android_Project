
#include <jni.h>
#include <string>
#include <algorithm>

namespace Alpha {

    constexpr int MIN_SPEED = 1;
    constexpr int MAX_SPEED = 20;

    int trainingSpeed = 1;
    bool engineRunning = true;

    std::string getVersion() {
        return "ALPHA PUBG Engine 1.1.0 | C++17";
    }

    std::string getStatus() {
        return engineRunning ? "CONNECTED" : "STOPPED";
    }

    int setTrainingSpeed(int speed) {
        trainingSpeed = std::clamp(
            speed, MIN_SPEED, MAX_SPEED
        );
        return trainingSpeed;
    }

    int getTrainingSpeed() {
        return trainingSpeed;
    }
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_alpha_pubg_MainActivity_nativeEngineVersion(
    JNIEnv* env, jobject) {

    return env->NewStringUTF(
        Alpha::getVersion().c_str()
    );
}

extern "C"
JNIEXPORT jstring JNICALL
Java_com_alpha_pubg_MainActivity_nativeEngineStatus(
    JNIEnv* env, jobject) {

    return env->NewStringUTF(
        Alpha::getStatus().c_str()
    );
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_alpha_pubg_MainActivity_nativeSetTrainingSpeed(
    JNIEnv*, jobject, jint speed) {

    return Alpha::setTrainingSpeed(speed);
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_alpha_pubg_MainActivity_nativeGetTrainingSpeed(
    JNIEnv*, jobject) {

    return Alpha::getTrainingSpeed();
}