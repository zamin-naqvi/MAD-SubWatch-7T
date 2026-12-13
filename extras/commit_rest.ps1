Set-Location (Split-Path -Parent $PSScriptRoot)
$c = Join-Path $PSScriptRoot "commit.ps1"
$m = "app/src/main"
& $c "Add animated splash, onboarding, login and signup with Firebase Auth" @("$m/AndroidManifest.xml", "$m/java/com/subwatch/app/App.java", "$m/java/com/subwatch/app/ui/SplashActivity.java", "$m/java/com/subwatch/app/ui/auth", "$m/java/com/subwatch/app/ui/InputSheet.java", "$m/res/layout/activity_splash.xml", "$m/res/layout/activity_onboarding.xml", "$m/res/layout/page_onboard_1.xml", "$m/res/layout/page_onboard_2.xml", "$m/res/layout/page_onboard_3.xml", "$m/res/layout/activity_login.xml", "$m/res/layout/activity_signup.xml", "$m/res/layout/view_auth_hero.xml", "$m/res/layout/sheet_input.xml")
& $c "Add home screen with bottom navigation and four fragments" @("$m/java/com/subwatch/app/ui/main", "$m/res/layout/activity_main.xml", "$m/res/layout/fragment_home.xml", "$m/res/layout/fragment_subscriptions.xml", "$m/res/layout/fragment_analytics.xml", "$m/res/layout/fragment_settings.xml", "$m/res/layout/item_stat_chip.xml", "$m/res/layout/view_tip.xml", "$m/res/layout/view_empty.xml", "$m/res/layout/item_category.xml", "$m/res/layout/item_legend.xml", "$m/res/layout/item_setting.xml")
& $c "Add RecyclerView adapters and CardView list items" @("$m/java/com/subwatch/app/ui/adapter", "$m/java/com/subwatch/app/ui/SubBinder.java", "$m/res/layout/item_subscription.xml", "$m/res/layout/item_wallet.xml", "$m/res/layout/item_upcoming.xml", "$m/res/layout/item_sub_row.xml")
& $c "Add subscription detail, add and edit screens for full CRUD" @("$m/java/com/subwatch/app/ui/detail", "$m/java/com/subwatch/app/ui/edit", "$m/res/layout/activity_detail.xml", "$m/res/layout/activity_edit.xml", "$m/res/layout/item_info_row.xml", "$m/res/layout/item_history.xml", "$m/res/layout/item_preset.xml")
& $c "Add bottom sheets, notifications sheet and renewal reminders" @("$m/java/com/subwatch/app/ui/NotificationsSheet.java", "$m/java/com/subwatch/app/ui/OptionSheet.java", "$m/java/com/subwatch/app/work", "$m/res/layout/sheet_list.xml", "$m/res/layout/item_option.xml")
& $c "Add Realtime Database activity history screen" @("$m/java/com/subwatch/app/ui/activity", "$m/res/layout/activity_log.xml", "$m/res/layout/item_activity.xml")
& $c "Add build, mockup and device test scripts" @("extras")
& $c "Add remaining project files" @(".")
"---"
git log --oneline
"--- status"
git status --short
