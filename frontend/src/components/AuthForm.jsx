import {Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle} from "@/components/ui/card.jsx";
import {useState} from "react";
import {Label} from "@/components/ui/label.jsx";
import {Input} from "@/components/ui/input.jsx";
import {Button} from "@/components/ui/button.jsx";
import {Eye, EyeOff} from "lucide-react";
import {Link, useNavigate} from "react-router-dom";
import PropTypes from "prop-types";

AuthForm.propTypes = {
    type: PropTypes.oneOf(['login', 'signup']).isRequired,
}

export default function AuthForm({type}) {
    const [values, setValues] = useState({
        username: '',
        password: ''
    });
    const [errors, setErrors] = useState({});
    const [serverError, setServerError] = useState("");
    const [success, setSuccess] = useState("");

    const [showPassword, setShowPassword] = useState(false)

    let navigate = useNavigate();

    const validate = () => {
        const newErrors = {}
        if (values.username.length < 6) {
            newErrors.username = "Username must be at least 6 characters"
        }
        if (values.password.length < 6) {
            newErrors.password = "Password must be at least 6 characters"
        }
        return newErrors;
    }

    const handleChange = (e) => {
        const {name, value} = e.target;
        setValues(prevValues => ({
            ...prevValues,
            [name]: value
        }));
        if (errors[name]) {
            setErrors({...errors, [name]: ""});
        }

        if (serverError) setServerError("");
    };

    const fetchUsers = async () => {
            const response = await fetch(`api/public/${type}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    username: values.username,
                    password: values.password
                })
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.detail);
            }

            const token = data.token;
            localStorage.setItem('jwt', token);
            console.log(token);
    }

    const handleSubmit = async (e) => {
        e.preventDefault();
        setServerError("");
        setSuccess("");

        const foundErrors = validate();
        if (Object.keys(foundErrors).length > 0) {
            setErrors(foundErrors);
            return;
        }

        try {
            await fetchUsers();
            setSuccess(`${type === "signup" ? "Signup" : "Login"} successful!`);
            navigate ('/Trade');

        } catch (err) {
            setServerError(err.message || "Something went wrong. Please try again later!");
        }
    }


    return (
        <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-blue-50 to-indigo-100 p-4">
            <Card className="w-full max-w-md">
                <CardHeader className="text-center">
                    <CardTitle className="text-2xl font-bold">
                        {type === "signup" ? "Create User" : "Log In"}
                    </CardTitle>
                    <CardDescription className={serverError ? "text-red-500": "text-green-500"}>
                        {serverError || success || "\u00A0"}
                    </CardDescription>
                </CardHeader>
                <form onSubmit={handleSubmit}>
                    <CardContent>
                        <div className="grid grid-rows-2 gap-4">
                            <div className="flex flex-col">
                                <Label htmlFor="username" className="mb-1">Username</Label>
                                <Input
                                    id="username"
                                    name="username"
                                    type="text"
                                    placeholder="johndoe"
                                    value={values.username}
                                    onChange={handleChange}
                                    required
                                />
                                <p className="text-red-500 text-sm mt-1 min-h-[1rem]">{errors.username || "\u00A0"}</p>
                            </div>
                            <div className="flex flex-col">
                                <Label htmlFor="password" className="mb-1">Password</Label>
                                <div className="relative">
                                    <Input
                                        id="password"
                                        name="password"
                                        type={showPassword ? "text" : "password"}
                                        placeholder="Create a strong password"
                                        value={values.password}
                                        onChange={handleChange}
                                        required
                                    />
                                    <Button
                                        type="button"
                                        variant="ghost"
                                        size="sm"
                                        className="absolute right-0 top-0 h-full px-3 py-2 hover:bg-transparent"
                                        onClick={() => setShowPassword(!showPassword)}
                                    >
                                        {showPassword ? <EyeOff className="h-4 w-4"/> : <Eye className="h-4 w-4"/>}
                                    </Button>
                                </div>
                                <p className="text-red-500 text-sm mt-1 min-h-[1rem]">{errors.password || "\u00A0"}</p>
                            </div>
                        </div>
                    </CardContent>
                    <CardFooter className="flex flex-col space-y-4 p-4">
                        <Button type="submit" className="w-full">
                            {type === "signup" ? "Sign up" : "Log in"}
                        </Button>
                        <div className="text-center text-sm text-gray-600">
                            {type === "signup" ? "Already have an account?" : "Don't have an account?"}
                            <Link to={type === "signup" ? "/login" : "/signup"}
                                  className="text-blue-600 hover:underline font-medium">
                                {type === "signup" ? " Log in" : " Sign up"}
                            </Link>
                        </div>
                    </CardFooter>
                </form>
            </Card>
        </div>
    );
}
