import {apiFetch} from "@/lib/api.js";
import {useQuery} from "@tanstack/react-query";

const fetchUserInfo = async () => {
    try {
        const response = await apiFetch("/api/user/me");
        return response.json();
    } catch (error) {
        console.error("Error fetching user info:", error);
    }
}

export function useUserInfo() {
    const query = useQuery({
        queryKey: ["userInfo"],
        queryFn: fetchUserInfo,
        refetchInterval: 60000 * 30,
    })

    return {
        ...query,
        refetchUserInfo: query.refetch,
    };
}