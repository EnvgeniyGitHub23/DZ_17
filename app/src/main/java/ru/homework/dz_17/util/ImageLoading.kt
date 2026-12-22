package ru.homework.dz_17.util

import android.widget.ImageView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import kotlinx.coroutines.launch
import ru.homework.dz_17.R

fun ImageView.loadPoster(url: String?, crop: Boolean = true) {
    // помним url, чтобы не поставить постер чужого фильма
    setTag(R.id.image_url_tag, url)
    setImageResource(R.drawable.ic_image_placeholder)

    if (url.isNullOrBlank()) return

    val owner = contextLifecycleOwner() ?: return
    owner.lifecycleScope.launch {
        val bytes = ImageLoader.get(url)
        if (bytes != null && getTag(R.id.image_url_tag) == url) {
            val request = Glide.with(this@loadPoster)
                .load(bytes)
                .error(R.drawable.ic_image_placeholder)
            // под обрезку в квадрат только плитки
            if (crop) request.transform(CenterCrop())
            request.into(this@loadPoster)
        }
    }
}

private fun ImageView.contextLifecycleOwner(): LifecycleOwner? {
    var context = context
    while (context is android.content.ContextWrapper) {
        if (context is LifecycleOwner) return context
        context = context.baseContext
    }
    return null
}