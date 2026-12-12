

const API_URL = "https://jsonplaceholder.typicode.com";

export async function getPosts() {
	const response = await fetch(`${API_URL}/posts`);

	if (!response.ok) {
		throw new Error("Failed to fetch posts");
	}

	const data = await response.json();

	return data;
}

