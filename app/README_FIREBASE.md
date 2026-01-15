# ⚠️ IMPORTANT: Firebase Configuration Required

## 📝 You MUST add your `google-services.json` file here!

### Location
Place the file in this directory:
```
app/google-services.json
```

### How to Get It

1. **Go to Firebase Console**
   - Visit: https://console.firebase.google.com/

2. **Create or Open Project**
   - Create new project: **SmartExpensePro**
   - Or open existing project

3. **Add Android App**
   - Click the Android icon
   - Enter package name: `com.example.smartexpensepro`
   - Register app

4. **Download google-services.json**
   - Download the configuration file
   - Place it in this `app/` directory

5. **Enable Firestore**
   - Go to Firestore Database
   - Click "Create database"
   - Select "Start in test mode"
   - Choose nearest location

### What It Should Look Like

```json
{
  "project_info": {
    "project_number": "123456789",
    "project_id": "smartexpensepro",
    "storage_bucket": "smartexpensepro.appspot.com"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:123456789:android:abcdef123456",
        "android_client_info": {
          "package_name": "com.example.smartexpensepro"
        }
      }
    }
  ]
}
```

### Without This File

❌ App will NOT build  
❌ Firebase will NOT work  
❌ Expense data will NOT save  
❌ Real-time sync will NOT function  

### With This File

✅ App builds successfully  
✅ Firebase connects  
✅ Expenses save to cloud  
✅ Real-time updates work  

---

**Don't forget this step!** 🔥
