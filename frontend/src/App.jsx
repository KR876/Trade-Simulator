function App() {
    return (
        <div className="min-h-screen bg-gradient-to-br from-blue-500 to-purple-600 flex items-center justify-center">
            <div className="bg-white p-8 rounded-xl shadow-2xl max-w-md">
                <h1 className="text-4xl font-bold text-gray-800 mb-4">
                    Test message
                </h1>
                <p className="text-gray-600 mb-6">
                    Testing again
                </p>
                <button className="bg-blue-500 hover:bg-blue-600 text-white font-semibold py-2 px-6 rounded-lg transition duration-200">
                    Crazy button
                </button>
            </div>
        </div>
    );
}

export default App;