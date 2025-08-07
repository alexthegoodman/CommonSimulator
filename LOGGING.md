# 📝 Logging Guide

## 🔍 **How to View Logs**

### **Android App Logs** 
Use `adb logcat` to view real-time Android logs:

```bash
# View all logs (very verbose)
adb logcat

# Filter by app package 
adb logcat --pid=$(adb shell pidof -s com.madebycommon.commonsimulator)

# Filter by specific tags
adb logcat -s StockRepository
adb logcat -s StockViewModel

# View logs with colors and filtering
adb logcat -v color | grep -E "(StockRepository|StockViewModel)"
```

### **FastAPI Server Logs**
Server logs appear in your terminal where you started the API:

```bash
cd api
uv run python main.py
# Logs will appear here in real-time
```

## 📊 **What You'll See**

### **Android App Logs** 🤖
- **StockViewModel**: UI state and loading progress
- **StockRepository**: Cache hits/misses and API calls
- Uses emojis for easy scanning: ✅ ❌ 🔄 📦 🌐 💾

Example output:
```
StockViewModel: 🔄 Starting to load stocks...
StockRepository: 🌐 Fetching fresh watchlist from API
StockRepository: ✅ API success: Received 10 watchlist stocks
StockRepository: 💾 Cached 10 fresh watchlist stocks
StockViewModel: ✅ Successfully loaded 10 stocks for UI
```

### **FastAPI Server Logs** 🐍
- **Request logging**: Every API call with timing
- **Cache status**: Database cache hits/misses  
- **Error handling**: API failures and fallbacks

Example output:
```
📱 GET /api/v1/stocks/watchlist - Client: 10.0.2.2
📊 Fetching watchlist for 10 symbols
📈 Getting quote for AAPL
💾 Cache status for AAPL: FOUND (age: 45.2min)
✅ GET /api/v1/stocks/watchlist - 200 - 0.234s
```

## 🎯 **Key Things to Watch**

### **Cache Behavior**
- **First run**: Will see API calls for all stocks
- **Subsequent runs**: Should use cached data (within 1 hour)
- **After 1 hour**: Fresh API calls will be made

### **Error Handling**  
- **API failures**: Will fall back to cached data
- **Network issues**: Graceful degradation with error messages
- **Missing data**: Clear logging of what went wrong

### **Performance**
- **API timing**: Each request shows response time
- **Cache hits**: Should be much faster than API calls
- **UI updates**: Loading states and data flow

## 🐛 **Debugging Tips**

1. **Start FastAPI first** then Android app
2. **Check network connectivity** between emulator and localhost
3. **Monitor both logs simultaneously** for full picture
4. **Look for emoji markers** to quickly spot issues
5. **Check timestamps** to correlate events

## 🚀 **Quick Test Commands**

```bash
# Terminal 1: Start API with logs
cd api && uv run python main.py

# Terminal 2: Watch Android logs  
adb logcat -s StockRepository:* StockViewModel:*

# Terminal 3: Install and run app
./gradlew installDebug && adb shell am start -n com.madebycommon.commonsimulator/.MainActivity
```

Now you can see exactly what's happening with your data flow! 🎉