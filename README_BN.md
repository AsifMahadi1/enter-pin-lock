# Wall-E Lock — আপনার নিজের App Lock (Kotlin, সম্পূর্ণ সোর্স)

## কী আছে
| ফিচার | অবস্থা |
|---|---|
| অ্যাপ লক (ফিঙ্গারপ্রিন্ট + PIN ব্যাকআপ) | ✅ |
| Wall-E চোখের অ্যানিমেশন (স্ক্যান = সোনালি ঘূর্ণি, সফল = সবুজ, ব্যর্থ = লাল + কাঁপুনি) | ✅ |
| অটো-লক (অ্যাপ ছাড়লে বা স্ক্রিন অফ হলে) | ✅ |
| SKIP বাটন → হোম স্ক্রিন | ✅ |
| Mask = নোটিফিকেশন লুকানো (সাথে অটো-লক) | ✅ |
| নিজের অ্যাপ খুলতেও PIN লাগে | ✅ |
| হোম স্ক্রিন থেকে অ্যাপ আইকন লুকানো | ❌ (Android-এ সাধারণ অ্যাপ পারে না → Nova Launcher-এর "Hide apps" ব্যবহার করুন) |
| Secure Wi-Fi / Secure Folder | ❌ (আলাদা অ্যাপ: WARP, Shelter — আগের প্ল্যান অনুযায়ী) |

## কম্পিউটার ছাড়া APK বানানোর উপায় (GitHub-এর ফ্রি সার্ভারে বিল্ড)
Termux-এ (F-Droid থেকে ইনস্টল):

```
pkg update && pkg install git unzip -y
termux-setup-storage
cd ~ && unzip ~/storage/downloads/WalleLock.zip
cd WalleLock
git init -b main
git add -A && git commit -m "Wall-E Lock v1"
git remote add origin https://github.com/<আপনার-ইউজারনেম>/walle-lock.git
git push -u origin main
```
(GitHub-এ আগে `walle-lock` নামে একটা **Private** খালি রিপো বানান; পাসওয়ার্ডের জায়গায় Personal Access Token দিন।)

তারপর: GitHub → রিপো → **Actions** → "Build APK" → সবুজ হলে নিচে **Artifacts → WalleLock-APK** ডাউনলোড (zip-এর ভেতরে app-debug.apk) → ফোনে ইনস্টল।

## ইনস্টলের পর (Android 13 — গুরুত্বপূর্ণ)
1. Settings → Apps → **Wall-E Lock** → ⋮ (উপরে ডানে) → **Allow restricted settings** (সাইডলোড অ্যাপে এটা না করলে Accessibility চালু করা যায় না)
2. অ্যাপ খুলুন → PIN বানান
3. **1. Accessibility** → Wall-E Lock → চালু
4. **2. Notifications** → Wall-E Lock → চালু
5. **3. Overlay** → অনুমতি দিন (ব্যাকআপ হিসেবে)
6. Settings → Apps → Wall-E Lock → Battery → **Unrestricted**; STAMINA বন্ধ রাখুন
7. তালিকা থেকে অ্যাপে **Lock** টিক দিন (নোটিফিকেশন লুকাতে **Mask**)
8. পরামর্শ: Settings অ্যাপ ও Play Store-ও Lock করুন, নাহলে কেউ আনইনস্টল করে ফেলতে পারে।

## সীমাবদ্ধতা (সৎ কথা)
- এটা Samsung Knox-এর মতো হার্ডওয়্যার সুরক্ষা নয়; কেউ Safe Mode বা সেটিংস থেকে অ্যাপ বন্ধ করলে লক কাজ করবে না (তাই Settings লক করুন)।
- ফিঙ্গারপ্রিন্ট প্রম্পট সিস্টেমের নিজস্ব ডায়ালগ; Wall-E চোখ তার পেছনে/পাশে অ্যানিমেট করে, আর চোখে ট্যাপ করলে আবার স্ক্যান শুরু হয়।
- কোড এখনো কোনো ডিভাইসে টেস্ট হয়নি। প্রথম বিল্ডে এরর এলে Actions-এর লগ আমাকে দিন, ঠিক করে দেব।
