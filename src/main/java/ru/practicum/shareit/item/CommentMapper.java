package ru.practicum.shareit.item;

import ru.practicum.shareit.item.dto.CommentDto;
import ru.practicum.shareit.item.model.Comment;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.user.User;

public class CommentMapper {
    public static CommentDto toCommentDto(Comment comment) {
        var newComment = new CommentDto();
        newComment.setId(comment.getId());
        newComment.setCreated(comment.getCreated());
        newComment.setText(comment.getText());
        newComment.setAuthorName(comment.getAuthor().getName());
        return newComment;
    }

    public static Comment toComment(CommentDto comment, Item item, User user) {
        var newComment = new Comment();
        newComment.setId(comment.getId());
        newComment.setCreated(comment.getCreated());
        newComment.setText(comment.getText());
        newComment.setAuthor(user);
        newComment.setItem(item);
        return newComment;
    }
}
