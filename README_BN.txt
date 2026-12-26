SARKAR TELECOM • STC IMO WORKER — FRESH TEST PROJECT
=====================================================

এই ZIP-এ একটি পরিষ্কার Android project এবং GitHub Actions build workflow আছে।
এটি প্রথমে Firebase Worker Login ও workerInbox-এর pending request পড়া পরীক্ষা করবে।

গুরুত্বপূর্ণ সীমাবদ্ধতা:
- এই সংস্করণ IMO Seller Page-এ স্বয়ংক্রিয়ভাবে ক্লিক/সার্চ করে না।
- Accessibility Service নেই। আগে Firebase/build স্থিতিশীলভাবে পরীক্ষা করা হবে।
- APK build করতে MainActivity.kt-তে Firebase Web API key বসাতে হবে।

আগে থেকে জানা Firebase তথ্য:
Project ID: stc-phone-worker
Auth domain: stc-phone-worker.firebaseapp.com
Realtime Database:
https://stc-phone-worker-default-rtdb.asia-southeast1.firebasedatabase.app/
Worker UID: lPXNhS2ixzTgGB2z4s7HjBpChhL2
Admin UID: KjYBTFgvf9WdUzsighRZkdO789v1
Android package: com.sarkartelecom.worker

একবারের সেটআপ:
1. Firebase Console খুলুন: https://console.firebase.google.com/
2. stc-phone-worker project নির্বাচন করুন।
3. Project settings > General > Your apps-এ Web app-এর Firebase SDK config থেকে apiKey নিন।
4. app/src/main/java/com/sarkartelecom/worker/MainActivity.kt ফাইলে
   REPLACE_WITH_FIREBASE_WEB_API_KEY লেখাটি আপনার Web API key দিয়ে বদলান।
5. GitHub repository-তে ZIP-এর ভেতরের সব ফাইল upload/extract করুন।
6. Actions tab > Build STC IMO Worker APK > Run workflow।
7. Build সফল হলে Actions run-এর Artifacts থেকে STC-IMO-Worker-APK ডাউনলোড করুন।

Firebase প্রস্তুতি:
- Authentication > Sign-in method-এ Email/Password চালু থাকতে হবে।
- Worker email/password Firebase Authentication-এ আগে থেকেই তৈরি থাকতে হবে।
- Worker account UID অবশ্যই উপরের Worker UID-এর সঙ্গে মিলতে হবে।
- Realtime Database rules-এ workerInbox/$workerUid read এবং workerResults/$workerUid/$requestId write অনুমোদিত থাকতে হবে।
- কোনো password বা private credential GitHub-এ commit করবেন না।

Seller Page (IMO app-এর ভেতরে খুলতে হবে):
https://static-act.imoim.net/oldpay/reseller/index.html?_wv=12&noTitleBar=1&sp=1&ap=agent_home

পুরোনো repository মুছে ফেলার আগে:
- এই ZIP-টি আগে নিজের ফোনে সংরক্ষণ করুন।
- পুরোনো repo delete না করেও নতুন ফাইল দিয়ে repo contents replace করা যায়।
- Firebase database rules/data মুছবেন না।
