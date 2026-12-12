
function Avatar({ id = 3 }) {
  return (
    <img
      src={`https://i.pravatar.cc/150?img=${id}`}
      alt="User avatar"
      className="w-10 h-10 rounded-full  border-gray-500 border-2 object-cover"
    />
  );
}

export default Avatar;
