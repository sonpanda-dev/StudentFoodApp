package com.example.studentfood.feature.community.comment

import com.example.studentfood.domain.model.community.Comment
import java.lang.Long
import java.util.function.ToLongFunction
import kotlin.Comparator
import kotlin.Int
import kotlin.String

/** Builds a depth-first comment list while preserving each reply's nesting level.  */
object CommentThreadFormatter {
    @JvmStatic
    fun flatten(source: MutableList<Comment?>?): MutableList<Comment?> {
        val result: MutableList<Comment?> = ArrayList<Comment?>()
        if (source == null || source.isEmpty()) return result

        val commentsById: MutableMap<String?, Comment?> = HashMap<String?, Comment?>()
        val repliesByParent: MutableMap<String?, MutableList<Comment?>> =
            HashMap<String?, MutableList<Comment?>>()
        val roots: MutableList<Comment?> = ArrayList<Comment?>()

        for (comment in source) {
            if (comment == null) continue
            comment.setReplyCount(0)
            comment.setDepth(0)
            if (comment.getCommentId() != null) commentsById.put(comment.getCommentId(), comment)
        }

        for (comment in source) {
            if (comment == null) continue
            val parentId = comment.getParentCommentId()
            if (parentId == null || parentId.trim { it <= ' ' }.isEmpty()
                || !commentsById.containsKey(parentId)
            ) {
                roots.add(comment)
            } else {
                repliesByParent.computeIfAbsent(parentId) { ignored: String? -> ArrayList<Comment?>() }
                    .add(comment)
            }
        }

        val newestFirst = Comparator { a: Comment?, b: Comment? ->
            Long.compare(
                b!!.getTimestamp(),
                a!!.getTimestamp()
            )
        }
        val oldestFirst =
            Comparator.comparingLong<Comment?>(ToLongFunction { obj: Comment? -> obj!!.getTimestamp() })
        roots.sortWith(newestFirst)
        for (replies in repliesByParent.values) replies.sortWith(oldestFirst)

        val visited: MutableSet<String?> = HashSet<String?>()
        for (root in roots) {
            append(root, 0, repliesByParent, visited, result)
        }

        // Retain comments whose parent chain is cyclic or malformed by treating them as roots.
        for (comment in source) {
            if (comment != null && (comment.getCommentId() == null || !visited.contains(comment.getCommentId()))) {
                append(comment, 0, repliesByParent, visited, result)
            }
        }
        return result
    }

    private fun append(
        comment: Comment?, depth: Int,
        repliesByParent: MutableMap<String?, MutableList<Comment?>>,
        visited: MutableSet<String?>, result: MutableList<Comment?>
    ) {
        if (comment == null || depth >= Comment.MAX_COMMENT_LEVELS) return
        val commentId = comment.getCommentId()
        if (commentId != null && !visited.add(commentId)) return

        comment.setDepth(depth)
        val replies = if (commentId == null) null else repliesByParent.get(commentId)
        comment.setReplyCount(
            if (depth < Comment.MAX_COMMENT_LEVELS - 1 && replies != null)
                replies.size
            else
                0
        )
        result.add(comment)

        if (replies == null || depth >= Comment.MAX_COMMENT_LEVELS - 1) return
        for (reply in replies) {
            append(reply, depth + 1, repliesByParent, visited, result)
        }
    }
}
