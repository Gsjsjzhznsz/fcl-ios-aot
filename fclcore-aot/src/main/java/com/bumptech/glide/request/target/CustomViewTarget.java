package com.bumptech.glide.request.target;
import android.graphics.drawable.Drawable;
import android.view.View;
import com.bumptech.glide.request.transition.Transition;
public abstract class CustomViewTarget<T extends View, Z> implements Target<Z> {
    protected final T view;
    public CustomViewTarget(T view) { this.view = view; }
    public abstract void onResourceReady(Z resource, Transition<? super Z> transition);
    protected abstract void onResourceCleared(Drawable placeholder);
    public void onLoadFailed(Drawable errorDrawable) {}
}
