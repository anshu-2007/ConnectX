import mongoose from "mongoose";
import Conversation from "../models/Conversation.js";
import Message from "../models/Message.js";

const populateConversation = (query) => {
    return query
        .populate("participants", "name email avatarUrl bio")
        .populate({
            path: "lastMessage",
            select: "text sender createdAt",
            populate: {
                path: "sender",
                select: "name email avatarUrl bio"
            }
        });
};

export const createConversation = async (req, res) => {
    try {
        const { userId } = req.body;
        const currentUserId = req.user._id;
        if (!mongoose.Types.ObjectId.isValid(userId)) {
            return res.status(400).json({
                success: false,
                message: "Invalid user ID"
            });
        }
        if (userId === currentUserId.toString()) {
            return res.status(400).json({
                success: false,
                message: "You cannot chat with yourself"
            });
        }
        let conversation = await Conversation.findOne({
            participants: {
                $all: [currentUserId, userId],
                $size: 2
            }
        });
        if (!conversation) {
            conversation = await Conversation.create({
                participants: [currentUserId, userId]
            });
        }
        conversation = await populateConversation(
            Conversation.findById(conversation._id)
        );
        return res.status(200).json({
            success: true,
            conversation
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: "Could not create conversation",
            error: error.message
        });
    }
};

export const getConversations = async (req, res) => {
    try {
        const conversations = await populateConversation(
            Conversation.find({
                participants: req.user._id
            }).sort({ updatedAt: -1 })
        );
        return res.status(200).json({
            success: true,
            conversations
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: "Could not fetch conversations",
            error: error.message
        });
    }
};

export const getMessages = async (req, res) => {
    try {
        const { conversationId } = req.params;
        if (!mongoose.Types.ObjectId.isValid(conversationId)) {
            return res.status(400).json({
                success: false,
                message: "Invalid conversation ID"
            });
        }
        const conversation = await Conversation.findOne({
            _id: conversationId,
            participants: req.user._id
        });
        if (!conversation) {
            return res.status(404).json({
                success: false,
                message: "Conversation not found"
            });
        }
        const limit = Math.min(
            Math.max(parseInt(req.query.limit, 10) || 50, 1),
            100
        );
        const messages = await Message.find({
            conversation: conversationId
        })
            .populate("sender", "name email avatarUrl bio")
            .sort({ createdAt: -1 })
            .limit(limit);
        return res.status(200).json({
            success: true,
            messages: messages.reverse()
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: "Could not fetch messages",
            error: error.message
        });
    }
};

export const sendMessage = async (req, res) => {
    try {
        const { conversationId } = req.params;
        const { text } = req.body;
        if (!mongoose.Types.ObjectId.isValid(conversationId)) {
            return res.status(400).json({
                success: false,
                message: "Invalid conversation ID"
            });
        }
        if (!text || !text.trim()) {
            return res.status(400).json({
                success: false,
                message: "Message cannot be empty"
            });
        }
        if (text.trim().length > 5000) {
            return res.status(400).json({
                success: false,
                message: "Message is too long"
            });
        }
        const conversation = await Conversation.findOne({
            _id: conversationId,
            participants: req.user._id
        });
        if (!conversation) {
            return res.status(404).json({
                success: false,
                message: "Conversation not found"
            });
        }
        const message = await Message.create({
            conversation: conversationId,
            sender: req.user._id,
            text: text.trim(),
            readBy: [req.user._id]
        });
        conversation.lastMessage = message._id;
        await conversation.save();
        await message.populate("sender", "name email avatarUrl bio");
        return res.status(201).json({
            success: true,
            message: "Message sent successfully",
            data: message
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: "Could not send message",
            error: error.message
        });
    }
};
