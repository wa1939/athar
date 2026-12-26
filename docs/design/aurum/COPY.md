<!-- Committed from the design workspace (branch feat/aurum-redesign). Source of truth for code; the clickable prototype the designer iterates in is a tool, not the spec. -->

# Athar · COPY.md (Aurum)

**Audience:** Gulf smartphone users replacing a TMOAP/Excel budget with a private, SMS-driven app; Arabic-first, English second. Tone: calm, concrete, no hype, no shame (Master Brief §2.2 promise 3).
**Languages:** Arabic (default, RTL) · English (LTR). UI direction follows the language.
**Provenance:** every string already in `feature/*/src/main/res/values{,-en}/strings.xml` is **reused verbatim** (marked ↻). Strings marked **new** are introduced by the redesign and need to be added to `values/strings.xml` (Arabic) and `values-en/strings.xml`.
**Rights:** all copy original to Athar. Merchant names never appear as logos — only as category-coloured monogram tiles.

## Rules

- Money: currency code **before** the figure, Latin digits, LTR-isolated, tabular: `ر.س <bdi>44.00</bdi>` (Arabic) / `SAR 44.00` (English).
- **Latin digits (0-9) in every language** — counts, dates, percentages, durations and money (product decision 2026-12-25). Arabic locales are pinned to `latn` for digits and separators; the percent sign follows the language — `٪` in Arabic, `%` in English — and currency symbols stay.
- Row subtitles are one line, ≤ 42 characters. Paragraphs live behind ⓘ (existing `*_body` strings).
- Destructive dialogs: title asks a question, body names what is lost, safe action first.

## Navigation (dock)

| Key | AR | EN | |
|---|---|---|---|
| nav_today | اليوم | Today | ↻ bottom bar |
| nav_trends | النمط | Trends | ↻ |
| nav_plan | الخطة | Plan | ↻ |
| nav_add | إضافة حركة | Add transaction | **new** (a11y label for the dock +) |
| nav_settings | الإعدادات | Settings | ↻ settings_screen_overline |

## Today

| Key | AR | EN | |
|---|---|---|---|
| today_net_for | صافي %1$s | Net for %1$s | **new** (month name) |
| today_vs_prior | %1$d٪ عن %2$s | %1$d%% vs %2$s | **new** |
| today_savings_rate | معدّل الادخار | Savings rate | **new** (README copy, not yet a string) |
| today_income / today_spending | الدخل / المصروف | Income / Spending | ↻ |
| today_goal_met | هدف الادخار %1$d٪ · تحقق | Savings goal %1$d%% · met | **new** |
| today_emergency_fund | صافي الثروة → صندوق الطوارئ | Emergency fund | **new** label |
| today_fund_months | %1$s أشهر | %1$s months | **new** |
| quick_add | إضافة · حركة يدوية | Add · transaction | **new** |
| quick_review | مراجعة · الحركات المعلّقة | Review · pending | **new** |
| quick_subs | الاشتراكات · %1$s شهريًا | Subscriptions · %1$s/mo | **new** |
| pending_title | بانتظار المراجعة | Awaiting review | **new** (was inside banner copy) |
| pending_confirm_all | تأكيد الكل | Confirm all | **new** (sibling of today_bulk_dismiss_all) |
| pending_suggested | مقترح | Suggested | **new** |
| today_section / today_net | اليوم · صافي اليوم | Today · Today's net | ↻ |
| today_recent | أحدث هذا الشهر | Recent this month | ↻ |
| add_title | إضافة حركة | Add transaction | **new** |
| add_amount_hint | المبلغ | Amount | ↻ |
| add_merchant_hint | المتجر أو الوصف | Merchant or description | **new** |
| add_save | حفظ الحركة | Save transaction | **new** |
| add_need_amount | أدخل المبلغ أولًا | Enter an amount first | **new** |
| add_saved | تمت إضافة %1$s · %2$s | Added %1$s · %2$s | **new** |
| hide_amounts | إخفاء المبالغ | Hide amounts | **new** (a11y) |

## Plan · Budget

| Key | AR | EN | |
|---|---|---|---|
| plan_budget | الميزانية | Budget | ↻ |
| budget_spent_of | المصروف من الميزانية | Spent of budget | **new** |
| budget_of | من | of | **new** |
| budget_day_caption | اليوم %1$d من %2$d · المتبقي %3$s | Day %1$d of %2$d · %3$s remaining | **new** |
| budget_envelopes | الظروف | Envelopes | **new** |
| budget_edit | تعديل | Edit | ↻ |
| budget_category_details | تفاصيل الفئة · %1$s | Category details · %1$s | **new** |

## Plan · Subscriptions

| Key | AR | EN | |
|---|---|---|---|
| plan_subs | الاشتراكات | Subscriptions | ↻ (recurring framing) |
| subs_remaining_month | المتبقي هذا الشهر | Remaining this month | **new** |
| subs_due_in | تستحق في %1$s | Due in %1$s | **new** |
| subs_of_total | %1$d من %2$d اشتراكات | %1$d of %2$d subscriptions | **new** |
| subs_monthly_total | المجموع الشهري · | Monthly total · | ↻ |
| subs_upcoming | القادمة | Upcoming | **new** |
| subs_sort_date | حسب التاريخ | By date | **new** |
| subs_paid_month | المدفوعة هذا الشهر | Paid this month | **new** |
| subs_paid | تم الدفع | Paid | **new** |
| subs_paused | الموقوفة · %1$d | Paused · %1$d | ↻ |
| subs_monthly | شهري | monthly | ↻ cadence |
| subs_due_tomorrow | غدًا · %1$s | Tomorrow · %1$s | **new** |
| subs_due_day | يوم %1$d | day %1$d | **new** |
| subs_add | إضافة اشتراك | Add subscription | ↻ (+ إضافة قاعدة) |
| subs_prev_month / subs_next_month | الشهر السابق / الشهر التالي | Previous / Next month | **new** (a11y) |
| subs_reactivate | إعادة تفعيل | Reactivate | ↻ |

## Plan · Goals · Investing

| Key | AR | EN | |
|---|---|---|---|
| plan_goals | الأهداف | Goals | ↻ |
| goals_monthly_total | %1$s شهريًا إلى %2$d أهداف | %1$s / mo into %2$d goals | **new** |
| goals_income_share | %1$d٪ من دخل الشهر مخصّص للأهداف | %1$d%% of this month's income goes to goals | **new** |
| goals_saved | المدخر | Saved | **new** |
| goals_monthly_deposit | الادخار الشهري | Monthly deposit | **new** |
| goals_reaches | موعد الوصول | Reaches goal | **new** |
| goals_add | هدف جديد | New goal | **new** |
| plan_invest | الاستثمارات | Investing | ↻ |
| invest_pool | صندوق العائلة | Family pool | ↻ |
| invest_return | ＋%1$s٪ العائد | +%1$s%% return | **new** |
| invest_allocation | التوزيع | Allocation | **new** |
| invest_contributors | المساهمون | Contributors | **new** |
| invest_add | إضافة مساهمة | Add contribution | **new** |

## Trends

| Key | AR | EN | |
|---|---|---|---|
| period_month / 3m / year / compare / custom | شهر · 3 أشهر · سنة · مقارنة · مخصص | Month · 3 months · Year · Compare · Custom | ↻ |
| trends_spending_month | المصروف · %1$s | Spending · %1$s | **new** |
| trends_of_income | %1$d٪ من الدخل | %1$d%% of income | ↻ (expense-as-%-of-income) |
| trends_monthly_spending | المصروف الشهري | Monthly spending | **new** |
| trends_last_6 | آخر 6 أشهر | last 6 months | **new** |
| trends_savings | الادخار | Savings | ↻ |
| trends_top_categories | أعلى الفئات | Top categories | **new** (no existing string) |

## Settings · root

| Key | AR | EN | |
|---|---|---|---|
| settings_search_hint | ابحث في الإعدادات | Search settings | **new** |
| settings_search_empty | لا نتائج لـ «%1$s» | No results for "%1$s" | **new** |
| settings_section_preferences | التفضيلات | Preferences | **new** (replaces الأساسيات as the first group name) |
| settings_appearance | المظهر | Appearance | **new** |
| settings_appearance_system / light / dark | حسب النظام · فاتح · داكن | Follow system · Light · Dark | **new** |
| settings_hijri_subtitle_on / off | يظهر بجانب الميلادي في «اليوم» · الميلادي فقط | Shown next to the Gregorian date on Today · Gregorian only | ↻ body_on/off |
| settings_section_messages | الرسائل | Messages | ↻ |
| settings_sms_enabled_value | مفعّلة · %1$d رسالة | Enabled · %1$d messages | **new** |
| settings_note_messages | تُقرأ رسائل البنوك محليًا على جهازك ولا تغادره أبدًا. | Bank SMS are read locally on your device. They never leave it. | ↻ sms_card_body_granted |
| settings_recording_subtitle_on / off | للمشتريات الواضحة فقط، دون تغيير السجل السابق · متوقف للرسائل الجديدة | Clearly evidenced purchases only; history unchanged · Off for new messages | ↻ |
| settings_section_data | بياناتك | Your data | ↻ |
| settings_note_data | النسخ الاحتياطية مشفّرة بكلمة مرور تختارها أنت، ولا يمكن استرجاعها بدونها. | Backups are encrypted with a passphrase you choose. They cannot be restored without it. | ↻ backup_body |
| settings_backup_last | آخر نسخة قبل %1$s | Last backup %1$s ago | **new** |
| settings_import_export | الاستيراد والتصدير | Import & export | **new** |
| settings_import_export_value | كشوف · TMOAP · CSV · PDF | Statements · TMOAP · CSV · PDF | **new** |
| settings_own_accounts_value | %1$d رقم محفوظ | %1$d numbers saved | ↻ own_accounts_saved |
| settings_section_categorization | التصنيف | Categorization | ↻ (was التصنيف الذكي) |
| settings_categories_value | %1$d تصنيفًا · %2$d قاعدة | %1$d categories · %2$d rules | **new** |
| settings_catalog_value | الإصدار %1$d · %2$d تاجرًا | Version %1$d · %2$d merchants | ↻ merchant_catalog_version |
| settings_catalog_subtitle_off | موقوف · القواعد المدمجة فقط | Off · bundled rules only | **new** |
| settings_bulk_value | %1$d حركة غير مصنّفة | %1$d uncategorized | **new** |
| settings_section_manage | الإدارة | Manage | **new** |
| settings_accounts_value | %1$d حسابات | %1$d accounts | **new** |
| settings_recurring_title / value | الاشتراكات والحركات المتكررة · %1$d نشطة · %2$s شهريًا | Subscriptions & recurring · %1$d active · %2$s/mo | **new** |
| settings_templates_value | %1$d قوالب | %1$d templates | **new** |
| settings_history_value | %1$d حركة | %1$d transactions | **new** |
| settings_sms_log_value | %1$d رسالة | %1$d messages | **new** |
| settings_activity_value | آخر إجراء قبل %1$s | Last action %1$s ago | **new** |
| settings_section_support | الدعم | Support | ↻ |
| settings_updates_value | عبر Obtainium | Via Obtainium | **new** |
| settings_diagnostics_value | تقرير منقّح | Redacted report | **new** |
| settings_community_value | %1$d قواعد للتصدير | %1$d rules to export | **new** |
| settings_about_value | الإصدار %1$s | Version %1$s | ↻ about_version |
| settings_footer_local | كل بياناتك محفوظة محليًا على جهازك. لا حسابات، لا خوادم، لا تتبع. | All your data is stored locally on your device. No accounts, no servers, no tracking. | ↻ about_local |
| settings_info_label | عن هذا الإعداد | About this setting | **new** (a11y) |

## Settings · Messages page

| Key | AR | EN | |
|---|---|---|---|
| settings_messages_title | الرسائل | Messages | ↻ |
| settings_sms_status_title | قراءة الرسائل مفعّلة | SMS reading enabled | ↻ card_title_granted |
| settings_sms_status_body | %1$d رسالة · %2$d تأكيدًا تلقائيًا · %3$d فشل | %1$d messages · %2$d auto-confirmed · %3$d failures | **new** |
| settings_scanning_section | الفحص | Scanning | **new** |
| settings_backfill_last | آخر فحص · %1$s | Last scan · %1$s | **new** |
| settings_backfill_done_short | تم فحص %1$d رسالة · %2$d للمعالجة | Scanned %1$d · %2$d queued | ↻ backfill_done |
| settings_rescan_subtitle | يمسح %1$d معلّقة ويعيد القراءة بأحدث القوالب | Clears %1$d pending and re-reads with the latest templates | **new** |
| settings_recover_value | %1$d حركة من إصدارات سابقة | %1$d from earlier builds | **new** |
| settings_recover_done_short | تم استرجاع %1$d حركة ✓ | Recovered %1$d ✓ | ↻ recover_done |
| settings_recording_section | التسجيل | Recording | **new** |
| settings_logs_section | السجلات والقوالب | Logs & templates | **new** |

## Settings · Import & export page

| Key | AR | EN | |
|---|---|---|---|
| settings_import_section / export_section | استيراد · تصدير | Import · Export | **new** |
| settings_csv_value | Excel · CSV · OFX | Excel · CSV · OFX | **new** |
| settings_tmoap_value | TMOAP | TMOAP | **new** |
| settings_csv_export_value | كل الحركات المؤكدة | All confirmed transactions | **new** |
| settings_tax_value | PDF · %1$d | PDF · %1$d | **new** |
| settings_diagnostics_json_value | JSON منقّح | Redacted JSON | **new** |
| settings_note_import | يعرض أثر معاينة قبل أي استيراد، ولا يحدّث شيئًا إلا بعد تأكيدك. | Athar previews every import first and changes nothing until you confirm. | **new** |

## Settings · CSV preview page

| Key | AR | EN | |
|---|---|---|---|
| settings_csv_preview_title | معاينة الاستيراد | Import preview | **new** |
| settings_csv_step | %1$d من %2$d · معاينة | %1$d of %2$d · Preview | **new** |
| settings_csv_rows_section | الصفوف · عيّنة | Rows · sample | **new** |
| settings_csv_toggle_note | انقر أي صف لتضمينه أو استبعاده. التعديلات تُحفظ قبل التأكيد. | Tap any row to include or exclude it. Edits are kept before confirming. | **new** |
| settings_csv_edited_chip | تم تعديله | edited | ↻ preview_row_edited |
| settings_csv_excluded_chip | مستبعد | excluded | ↻ preview_row_excluded |

## Settings · Bulk categorize wizard

| Key | AR | EN | |
|---|---|---|---|
| settings_bulk_step1_title / body | انسخ موجّه التصنيف · موجّه جاهز يشرح لـ ChatGPT أو Claude كيف يصنّف الملف. | Copy the AI prompt · A ready prompt that tells ChatGPT or Claude how to classify the file. | **new** (condensed) |
| settings_bulk_step2_title / body | صدّر الحركات غير المصنّفة · ملف CSV مرتّب حسب التجار المتكررين مع خيارات الفئات الصالحة. | Export uncategorized transactions · A CSV grouped by recurring merchants with the valid category options. | **new** |
| settings_bulk_step3_title / body | استورد الملف المعبّأ · أثر يعرض المعاينة أولًا: التحديثات والقواعد والتخطّي وأثر الفئات. | Import the filled file · Athar shows a preview first: updates, rules, skips and category impact. | **new** |
| settings_bulk_uncategorized_card | %1$d حركة غير مصنّفة · %2$d تاجرًا متكررًا · ما عدا التحويلات | %1$d uncategorized transactions · %2$d recurring merchants · transfers excluded | **new** |
| settings_bulk_preview_title | معاينة | Preview | **new** |
| settings_bulk_export_private / full | تصدير خاص CSV · مع نص الرسائل | Export private CSV · With SMS text | ↻ |
| settings_bulk_import_action | استيراد المصنّف | Import categorized | ↻ |
| settings_bulk_apply | تطبيق الاستيراد | Apply import | ↻ action_confirm_import |
| settings_bulk_cancel_preview | إلغاء المعاينة | Cancel preview | ↻ |

## Sheets & dialogs

| Key | AR | EN | |
|---|---|---|---|
| currency_search_hint | ابحث عن عملة | Search currency | **new** |
| currency_no_results | لا نتائج | No results | **new** |
| language_sheet_note | نعيد تحميل الشاشة تلقائيًا لتطبيق اللغة الجديدة. | The screen reloads to apply the new language. | ↻ language_body |
| backup_encryption_note | التشفير AES-256-GCM · المفتاح لا يغادر جهازك | AES-256-GCM encryption · the key never leaves your device | **new** |
| backup_passphrase_short | اكتب كلمة مرور من 4 أحرف على الأقل | Enter a passphrase of at least 4 characters | **new** |
| backup_mode_import / export | استرجاع نسخة موجودة · تصدير نسخة جديدة | Restore an existing backup · Export a new backup | **new** |
| own_saved_short | تم الحفظ · %1$d رقم محفوظ | Saved · %1$d account numbers stored | ↻ |
| about_releases | صفحة الإصدارات | Releases page | ↻ updates_action_releases |
| rescan_keep_data | إبقاء البيانات الحالية | Keep current data | ↻ rescan_confirm_cancel |
| sheet_close | إغلاق | Close | ↻ action_close |

## Unresolved claims (omit from UI until verified)

- "آخر نسخة قبل 3 أيام" — the app does not currently store a backup timestamp; show the row without a value until `lastBackupAt` exists.
- "981 تأكيدًا تلقائيًا · 0 فشل" on the Messages status card — these are the README corpus numbers; wire to live counts or drop.
- Savings-goal ring "6.5 أشهر" emergency-fund coverage — needs the fund target in Plan; hide the chip when no target is set.
