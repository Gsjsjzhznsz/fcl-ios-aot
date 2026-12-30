package com.bumptech.glide;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.bitmap.DownsampleStrategy;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;

public class Glide {
    public static class RequestBuilder<T> {
        public RequestBuilder<T> load(Object model) { return this; }
        public RequestBuilder<T> placeholder(int resId) { return this; }
        public RequestBuilder<T> placeholder(Drawable d) { return this; }
        public RequestBuilder<T> error(int resId) { return this; }
        public RequestBuilder<T> error(Drawable d) { return this; }
        public RequestBuilder<T> centerCrop() { return this; }
        public RequestBuilder<T> fitCenter() { return this; }
        public RequestBuilder<T> circleCrop() { return this; }
        public RequestBuilder<T> override(int w, int h) { return this; }
        public RequestBuilder<T> override(int size) { return this; }
        public RequestBuilder<T> skipMemoryCache(boolean skip) { return this; }
        public RequestBuilder<T> diskCacheStrategy(DiskCacheStrategy s) { return this; }
        public RequestBuilder<T> downsample(DownsampleStrategy s) { return this; }
        public RequestBuilder<T> listener(RequestListener<T> l) { return this; }
        public RequestBuilder<T> addListener(RequestListener<T> l) { return this; }
        public void into(ImageView view) {}
        public <Y extends Target<T>> Y into(Y target) { return target; }
    }
    public static class RequestManager {
        public RequestBuilder<Drawable> load(Object model) { return new RequestBuilder<>(); }
        public RequestBuilder<Bitmap> asBitmap() { return new RequestBuilder<>(); }
        public RequestBuilder<Drawable> asDrawable() { return new RequestBuilder<>(); }
        public RequestBuilder<com.bumptech.glide.load.resource.gif.GifDrawable> asGif() { return new RequestBuilder<>(); }
        public void clear(View view) {}
    }
    public static RequestManager with(Context c) { return new RequestManager(); }
    public static RequestManager with(View v) { return new RequestManager(); }
    public static Glide get(Context c) { return new Glide(); }
    public void clearMemory() {}
    public void clearDiskCache() {}
}
