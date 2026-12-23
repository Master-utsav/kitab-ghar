"use client";

import { Suspense, useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import { Loader2 } from "lucide-react";
import { toast } from "sonner";
import { useAuth } from "@/context/AuthContext";
import { Card, CardContent } from "@/components/ui/card";

function OAuth2CallbackContent() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const { setTokensAndLoadUser } = useAuth();
  const [status, setStatus] = useState("Completing OAuth2 sign-in...");

  useEffect(() => {
    const accessToken = searchParams.get("accessToken");
    const refreshToken = searchParams.get("refreshToken");

    if (!accessToken || !refreshToken) {
      setStatus("Missing authentication tokens from provider.");
      toast.error("OAuth2 callback did not return tokens.");
      const timer = setTimeout(() => router.replace("/login"), 1800);
      return () => clearTimeout(timer);
    }

    (async () => {
      const user = await setTokensAndLoadUser(accessToken, refreshToken);
      if (user) {
        toast.success(`Signed in as ${user.userName}`);
        router.replace(user.role === "ADMIN" ? "/admin" : "/books");
      } else {
        setStatus("Unable to load user profile.");
        toast.error("Could not complete OAuth2 login.");
        router.replace("/login");
      }
    })();
  }, [router, searchParams, setTokensAndLoadUser]);

  return (
    <div className="paper-grid flex min-h-[calc(100vh-12rem)] items-center justify-center px-4">
      <Card className="w-full max-w-sm">
        <CardContent className="flex flex-col items-center gap-3 py-10 text-center">
          <Loader2 className="h-7 w-7 animate-spin text-primary" />
          <p className="font-serif text-lg font-medium">{status}</p>
        </CardContent>
      </Card>
    </div>
  );
}

export default function OAuth2CallbackPage() {
  return (
    <Suspense
      fallback={
        <div className="py-20 text-center text-sm text-muted-foreground">
          Completing sign-in...
        </div>
      }
    >
      <OAuth2CallbackContent />
    </Suspense>
  );
}
