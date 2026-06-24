# 🧪 Test Your Supabase Connection

## Step 1: Test with Browser (Quick Check)

Open this URL in your browser:
```
https://anszxgjbzkvbgewlbbxz.supabase.co/rest/v1/prayer_times?select=*&apikey=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFuc3p4Z2piemt2Ymdld2xiYnh6Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTQ1NjA5NTEsImV4cCI6MjA3MDEzNjk1MX0.dT_oBszeV1fmv_Q3TLf-5uVbPHuVTHMydxcC-1j_qgk
```

**Expected Result:**
```json
[{"id":1,"fajr":"5:30 AM","dhuhr":"12:45 PM","asr":"4:15 PM","maghrib":"6:45 PM","isha":"8:30 PM","jumaa":"1:15 PM","iqamah_fajr":"5:45 AM","iqamah_dhuhr":"1:00 PM","iqamah_asr":"4:30 PM","iqamah_maghrib":"6:50 PM","iqamah_isha":"8:45 PM","iqamah_jumaa":"1:30 PM","updated_by":"system","updated_at":1754560951000}]
```

**If you get an error:**
- Table doesn't exist → Create the table using the SQL I provided
- Permission denied → Disable RLS: `ALTER TABLE prayer_times DISABLE ROW LEVEL SECURITY;`
- 404 error → Wrong project URL

## Step 2: Test Manual Update

In your Supabase dashboard:
1. Go to **Table Editor**
2. Find the `prayer_times` table
3. Click on the row with `id = 1`
4. Change `fajr` from `5:30 AM` to `5:35 AM`
5. Click **Save**

Then refresh the browser URL above - you should see the new time.

## Step 3: Check App Logs

When you run your app, look for these logs:

**✅ Success Logs:**
```
🔗 SUPABASE: Using URL: https://anszxgjbzkvbgewlbbxz.supabase.co
🔑 SUPABASE: Using Key: eyJhbGciOiJIUzI1NiIsInR5...
✅ SUPABASE CONNECTION: SUCCESS - Realtime updates will work!
SUCCESS: Prayer times fetched from Supabase - Fajr: 5:30 AM
🔄 SUPABASE POLLING: Checking for updates...
```

**❌ Error Logs:**
```
❌ SUPABASE CONNECTION: FAILED - Using local storage only
ERROR: HTTP 404 - Table not found
ERROR: HTTP 401 - Unauthorized
```

## Step 4: Test Cross-Device Sync

1. **Install app on 2 devices**
2. **Check both devices show same prayer times**
3. **On Device A**: Enter password `islamistrue`, change Fajr to `5:40 AM`, save
4. **On Device B**: Wait 2-3 seconds, Fajr should change to `5:40 AM` automatically

## Common Issues:

### Issue: "Table doesn't exist"
**Solution**: Run the CREATE TABLE SQL in your Supabase SQL Editor

### Issue: "Permission denied" 
**Solution**: Run `ALTER TABLE prayer_times DISABLE ROW LEVEL SECURITY;`

### Issue: "Connection failed"
**Solution**: Check your internet connection and Supabase project status

### Issue: "No sync happening"
**Solution**: 
1. Verify table exists and has data
2. Check app logs for errors
3. Test the browser URL above
4. Make sure both devices have internet

## Quick Debug:

If sync isn't working, try this:
1. **Manual test**: Change prayer time directly in Supabase dashboard
2. **Force refresh**: Close and reopen the app
3. **Check logs**: Look for success/error messages
4. **Browser test**: Use the URL above to verify API works
