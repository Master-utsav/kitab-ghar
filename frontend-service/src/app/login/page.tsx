"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { BookOpen, Loader2, LogIn } from "lucide-react";
import { toast } from "sonner";
import { API_BASE_URL } from "@/lib/api";
import { useAuth } from "@/context/AuthContext";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { extractErrorMessage } from "@/lib/utils";

export default function LoginPage() {
  const router = useRouter();
  const { login } = useAuth();
  const [userNameOrEmail, setUserNameOrEmail] = useState("");
  const [password, setPassword] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const user = await login({ userNameOrEmail, password });
      toast.success(`Welcome back, ${user.userName}!`);
      router.push(user.role === "ADMIN" ? "/admin" : "/books");
    } catch (err) {
      toast.error(extractErrorMessage(err, "Invalid credentials"));
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="paper-grid flex min-h-[calc(100vh-10rem)] items-center justify-center px-4 py-12">
      <Card className="looseleaf-margin w-full max-w-md pl-4">
        <CardHeader className="text-center pb-4">
          <div className="mx-auto mb-2 flex h-11 w-11 items-center justify-center rounded-md bg-primary text-primary-foreground shadow-xs">
            <BookOpen className="h-5 w-5" />
          </div>
          <CardTitle className="text-2xl">Sign in to Kitab Ghar</CardTitle>
          <CardDescription>
            Open your reader card to manage orders and bookmarks.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-5">
          <form onSubmit={handleSubmit} className="space-y-4">
            <div className="space-y-1.5">
              <Label htmlFor="identifier">Username or Email</Label>
              <Input
                id="identifier"
                value={userNameOrEmail}
                onChange={(e) => setUserNameOrEmail(e.target.value)}
                placeholder="reader@kitabghar.org"
                required
              />
            </div>
            <div className="space-y-1.5">
              <Label htmlFor="password">Password</Label>
              <Input
                id="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="Enter your password"
                required
              />
            </div>
            <Button type="submit" className="w-full" size="lg" disabled={submitting}>
              {submitting ? (
                <>
                  <Loader2 className="h-4 w-4 animate-spin" />
                  Signing in...
                </>
              ) : (
                <>
                  <LogIn className="h-4 w-4" />
                  Sign In
                </>
              )}
            </Button>
          </form>

          <div className="relative">
            <Separator />
            <span className="absolute left-1/2 top-1/2 -translate-x-1/2 -translate-y-1/2 bg-card px-2 text-[11px] uppercase tracking-wider text-muted-foreground">
              Or continue with
            </span>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <Button variant="outline" asChild>
              <a href={`${API_BASE_URL}/oauth2/authorization/google`}>
                Google
              </a>
            </Button>
            <Button variant="outline" asChild>
              <a href={`${API_BASE_URL}/oauth2/authorization/github`}>
                GitHub
              </a>
            </Button>
          </div>

          <p className="text-center text-sm text-muted-foreground">
            New to the book house?{" "}
            <Link
              href="/signup"
              className="font-medium text-primary hover:underline"
            >
              Create a reader card
            </Link>
          </p>
        </CardContent>
      </Card>
    </div>
  );
}
