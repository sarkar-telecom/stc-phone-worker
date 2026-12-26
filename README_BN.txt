STC IMO Worker - প্রাথমিক Android ভিত্তি

এই সংস্করণে Worker Firebase Email/Password login এবং workerInbox/{WORKER_UID} থেকে Request পড়ার ভিত্তি আছে।
Accessibility Service IMO অ্যাপের দৃশ্যমান লেখা Logcat-এ শনাক্ত করার জন্য প্রস্তুত।

এটি এখনো সম্পূর্ণ অটোমেশন নয়: IMO Seller UI-তে Add User, Phone/ID নির্বাচন, ইনপুট এবং live result-এর
প্রকৃত accessibility view পরীক্ষা না করে স্বয়ংক্রিয় ক্লিক চালু করা হয়নি। এই build কোনো রিচার্জ Confirm করে না
এবং এখনো workerResults-এ ফলাফল লেখে না।

Firebase Console-এ Android app package name com.sarkartelecom.worker যোগ করে google-services.json
ডাউনলোড করে app/ ফোল্ডারে রাখতে হবে। এরপর GitHub-এ project upload করলে Actions থেকে debug APK build হবে।
Worker account-এর email/password অ্যাপের login screen-এ লিখবেন; source code-এ রাখবেন না.
