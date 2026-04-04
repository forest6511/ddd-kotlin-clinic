// billing モジュール
// 請求 Bounded Context
// ACL 経由で scheduling BC のドメインイベントを変換する

dependencies {
    // scheduling BC のドメインイベントを ACL で変換するため参照
    implementation(project(":scheduling"))
}
