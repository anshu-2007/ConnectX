import User from "../models/User.js";
export const searchUsers = async (req, res) => {
    try {
        const query = req.query.search?.trim();
        if (!query || query.length < 2) {
            return res.status(200).json({
                success: true,
                users: []
            });
        }
        const users = await User.find({
            _id: { $ne: req.user._id },
            $or: [
                { name: { $regex: query, $options: "i" } },
                { email: { $regex: query, $options: "i" } }
            ]
        })
            .select("name email")
            .limit(20);
        return res.status(200).json({
            success: true,
            users
        });
    } catch (error) {
        return res.status(500).json({
            success: false,
            message: "Could not search users",
            error: error.message
        });
    }
};
