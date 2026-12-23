use jni::objects::JClass;
use jni::sys::jstring;
use jni::JNIEnv;

#[no_mangle]
pub extern "system" fn Java_com_codex_glassgallery_MainActivity_nativeGreeting(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    env.new_string("GlassGallery Rust Engine")
        .expect("Could not create Java string")
        .into_raw()
}
